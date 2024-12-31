#!/usr/bin/env python3

import base64
import requests
from random import randint
from sage.all import (
    # For prime fields
    Integers,
    # For polynomials and finite fields
    PolynomialRing, GF,
    # For random exponents / private keys
    randint,
)

def bitstr_le_to_poly(b64_str):
    """
    Decode a bitstring in little-endian order (url-safe base64) into a GF(2) polynomial.
    E.g. if m=8, then b64_str decodes to 1 byte (8 bits).
    That byte is reversed bit order for polynomial representation.
    """
    b64_str += "=" * ((4 - len(b64_str) % 4) % 4)  # fix padding
    raw = base64.urlsafe_b64decode(b64_str)

    PR = PolynomialRing(GF(2), 'x')
    x = PR.gen()
    p = PR(0)

    for byte_i, byte_val in enumerate(raw):
        for bit_offset in range(8):
            if byte_val & (1 << bit_offset):
                # that means x^(byte_i*8 + bit_offset) is present
                p += x**(byte_i*8 + bit_offset)

    return p

def base64_bigendian_to_int(b64_str):
    """
    Decode url-safe base64, big-endian to integer.
    """
    b64_str += "=" * ((4 - len(b64_str) % 4) % 4)  # fix padding
    raw = base64.urlsafe_b64decode(b64_str)
    val = 0
    for byte in raw:
        val = (val << 8) | byte
    return val

def get_list2_solution_challenge(api_base_url, student_id):
    """
    GET the Diffie-Hellman challenge from /submit/list2/{student_id}/solution
    which returns a JSON like:
      {
        "session_id": ...,
        "modp_params": ..., "modp_challenge": ...,
        "f2m_params":  ..., "f2m_challenge":  ...,
        "fpk_params":  ..., "fpk_challenge":  ...
        ...
      }
    """
    url = f"{api_base_url}/submit/list2/{student_id}/solution"
    print(f"\n=== GET {url} ===")
    resp = requests.get(url)
    print("Status:", resp.status_code)
    print("Response text:", resp.text, "\n")

    resp.raise_for_status()
    data = resp.json()

    return data

def diffie_hellman_modp(modp_params, modp_challenge):
    """
    Perform DH in Z/pZ given:
      modp_params = {'name':..., 'modulus':..., 'generator':..., 'order':...}
      modp_challenge = {'public': ...}  # server ephemeral key, typically

    Returns:
      {"public": <base64>, "shared": <base64>}
    """

    # print("\n--- diffie_hellman_modp() ---")
    p_str = modp_params["modulus"]
    g_str = modp_params["generator"]
    q_str = modp_params["order"]
    p = base64_bigendian_to_int(p_str)
    g = base64_bigendian_to_int(g_str)
    q = base64_bigendian_to_int(q_str)

    # print(f" p={p}\n g={g}\n q={q}")

    # The server ephemeral might be in modp_challenge["public"]
    server_pub_str = modp_challenge["public"]
    server_pub = base64_bigendian_to_int(server_pub_str)
    # print(" Server ephemeral pub (B) =", server_pub)

    # Our random exponent
    a = randint(1, q-1)

    return p, g, q, a, server_pub

def diffie_hellman_fpk(fpk_params, fpk_challenge):
    """
    Perform DH in GF(p^k) given:
      fpk_params = { 'prime_base':..., 'extension':..., 'modulus':..., 'generator':..., 'order':...}
      fpk_challenge = {'public': [...] } # server ephemeral
    Returns:
      {"public": [...], "shared": [...]}
    """
    # print("\n--- diffie_hellman_fpk() ---")

    p_str = fpk_params["prime_base"]
    k = fpk_params["extension"]
    mod_poly_list = fpk_params["modulus"]
    gen_poly_list = fpk_params["generator"]
    q_str = fpk_params["order"]

    # The server ephemeral
    server_pub_list = fpk_challenge["public"]

    # Convert base p
    p = base64_bigendian_to_int(p_str)
    # print(f" p={p}\n k={k}")

    q = base64_bigendian_to_int(q_str)
    # print(" q =", q)

    # Build field polynomial
    Zp = GF(p)
    PR = PolynomialRing(Zp, 'x')
    x = PR.gen()

    partial_poly = PR(0)
    mod_coeffs = poly_list_bigendian_to_poly(mod_poly_list)
    for i, c in enumerate(mod_coeffs):
        partial_poly += PR(c)*(x**i)

    if partial_poly.degree() < k:
        partial_poly += x**k
        print(" Adjusted polynomial to degree k")

    # GF(p^k)
    Fpk = GF(p**k, name='alpha', modulus=partial_poly)

    # Generator
    g_poly = PR(0)
    gen_coeffs = poly_list_bigendian_to_poly(gen_poly_list)
    for i, c in enumerate(gen_coeffs):
        g_poly += PR(c)*(x**i)
    g = Fpk(g_poly)

    # Server ephemeral
    server_pub_poly = PR(0)
    server_pub_coeffs = [base64_bigendian_to_int(c) for c in server_pub_list]
    for i, cval in enumerate(server_pub_coeffs):
        server_pub_poly += PR(cval)*(x**i)
    server_pub = Fpk(server_pub_poly)

    # Our private exponent
    a = randint(1, q-1)
    # print(" a =", a)

    # Public = g^a
    A = g**a
    # Shared = (server_pub)^a
    shared = server_pub**a

    # Convert to list-of-coeffs
    A_list_b64 = poly_to_poly_list_bigendian(A.polynomial(), k)
    shared_list_b64 = poly_to_poly_list_bigendian(shared.polynomial(), k)

    # print(" public:", A_list_b64)
    # print(" shared:", shared_list_b64)

    return {
        "public": A_list_b64,
        "shared": shared_list_b64
    }


def encode_polynomial_as_int(terms):
    """
    Encode a polynomial in GF(2^k) as an integer.

    :param terms: List of powers of x with non-zero coefficients (e.g., [2048, 1024, 12, 11, 9, 7, 4, 3, 0]).
    :return: Integer representation of the polynomial.
    """
    encoded = 0
    for term in terms:
        encoded |= 1 << term  # Set the bit corresponding to the power of x
    return encoded

def diffie_hellman_f2m(f2m_params, f2m_challenge):
    """
    Perform DH in GF(2^m) given:
      f2m_params = { 'extension':..., 'modulus':..., 'generator':..., 'order':...}
      f2m_challenge = {'public': ...} # server ephemeral
    Returns:
      {"public": <base64>, "shared": <base64>}
    """
    # print("\n--- diffie_hellman_f2m() ---")

    m = f2m_params["extension"]
    poly_mod_str = f2m_params["modulus"]
    g_str = f2m_params["generator"]
    q_str = f2m_params["order"]

    server_pub_str = f2m_challenge["public"]

    # print(f" m={m}\n q_str={q_str}")
    partial_poly = bitstr_le_to_poly(poly_mod_str)

    # Possibly add x^m if missing
    if partial_poly.degree() < m:
        PRtemp = PolynomialRing(GF(2), 'x')
        xtemp = PRtemp.gen()
        poly_mod = xtemp**m + partial_poly
        print(" Adjusted polynomial to degree m")
    else:
        poly_mod = partial_poly

    q = base64_bigendian_to_int(q_str)
    # print(f" q={q}, deg(poly_mod)={poly_mod.degree()}")


    # Construct GF(2^m)
    F2m = GF(2**m, name='a', modulus=poly_mod)

    # Generator
    g_poly = bitstr_le_to_poly(g_str)
    g = F2m(g_poly)

    # Server ephemeral
    server_pub_poly = bitstr_le_to_poly(server_pub_str)
    server_pub = F2m(server_pub_poly)

    # Our private exponent
    priv = randint(1, q-1)
    # print(" priv =", priv)

    pub = g**priv
    shared = server_pub**priv

    return encode_polynomial_as_int(poly_mod.exponents()), encode_polynomial_as_int(g_poly.exponents()), q, priv, encode_polynomial_as_int(server_pub_poly.exponents()), m

def diffie_hellman_fpk(fpk_params, fpk_challenge):
    """
    Perform DH in GF(p^k) given:
      fpk_params = { 'prime_base':..., 'extension':..., 'modulus':..., 'generator':..., 'order':...}
      fpk_challenge = {'public': [...] } # server ephemeral
    Returns:
      {"public": [...], "shared": [...]}
    """
    # print("\n--- diffie_hellman_fpk() ---")

    p_str = fpk_params["prime_base"]
    k = fpk_params["extension"]
    mod_poly_list = fpk_params["modulus"]
    gen_poly_list = fpk_params["generator"]
    q_str = fpk_params["order"]

    # The server ephemeral
    server_pub_list = fpk_challenge["public"]

    # Convert base p
    p = base64_bigendian_to_int(p_str)
    # print(f" p={p}\n k={k}")

    q = base64_bigendian_to_int(q_str)
    # print(" q =", q)

    # Build field polynomial
    Zp = GF(p)
    PR = PolynomialRing(Zp, 'x')
    x = PR.gen()

    partial_poly = PR(0)
    mod_coeffs = poly_list_bigendian_to_poly(mod_poly_list)
    for i, c in enumerate(mod_coeffs):
        partial_poly += PR(c)*(x**i)

    if partial_poly.degree() < k:
        partial_poly += x**k
        print(" Adjusted polynomial to degree k")

    # GF(p^k)
    Fpk = GF(p**k, name='alpha', modulus=partial_poly)

    # Generator
    g_poly = PR(0)
    gen_coeffs = poly_list_bigendian_to_poly(gen_poly_list)
    for i, c in enumerate(gen_coeffs):
        g_poly += PR(c)*(x**i)
    g = Fpk(g_poly)

    # Server ephemeral
    server_pub_poly = PR(0)
    server_pub_coeffs = [base64_bigendian_to_int(c) for c in server_pub_list]
    for i, cval in enumerate(server_pub_coeffs):
        server_pub_poly += PR(cval)*(x**i)
    server_pub = Fpk(server_pub_poly)

    # Our private exponent
    a = randint(1, q-1)
    # print(" a =", a)

    # Public = g^a
    A = g**a
    # Shared = (server_pub)^a
    shared = server_pub**a

    # Convert to list-of-coeffs
    A_list_b64 = poly_to_poly_list_bigendian(A.polynomial(), k)
    shared_list_b64 = poly_to_poly_list_bigendian(shared.polynomial(), k)

    # print(" public:", A_list_b64)
    # print(" shared:", shared_list_b64)

    return {
        "public": A_list_b64,
        "shared": shared_list_b64
    }

def main():
    # Example base URL of the FastAPI
    # Replace with your actual server's endpoint
    api_base_url = "https://crypto24.random-oracle.xyz"
    student_id = 261749

    challenge_data = get_list2_solution_challenge(api_base_url, student_id)
    session_id = challenge_data["session_id"]
    modp_params = challenge_data["modp_params"]
    modp_challenge = challenge_data["modp_challenge"]
    f2m_params = challenge_data["f2m_params"]
    f2m_challenge = challenge_data["f2m_challenge"]
    fpk_params = challenge_data["fpk_params"]
    fpk_challenge = challenge_data["fpk_challenge"]

    print("session id: ", session_id)

    tup = diffie_hellman_modp(modp_params, modp_challenge)
    p,g,q,a,pub = tup
    print("GF(p)")
    print("p: ", p)
    print("g: ", g)
    print("q: ", q)
    print("a: ", a)
    print("pub: ", pub)

    print("")
    tup = diffie_hellman_f2m(f2m_params, f2m_challenge)
    poly_mod, g_poly, q, priv, server_pub_poly, extension = tup
    print("GF(2^m)")
    print("poly_mod: ", poly_mod)
    print("g_poly: ", g_poly)
    print("q: ", q)
    print("priv:", priv)
    print("server pub: ", server_pub_poly)
    print("extension: ", extension)

    print("")
    print("GF(p^k)")

if __name__ == "__main__":
    main()