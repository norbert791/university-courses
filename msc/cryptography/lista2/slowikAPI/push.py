from argparse import ArgumentParser
import base64
import json
import requests


def encode_int_str_to_hex_bytes(data: str) -> str:
    to_hex = hex(int(data))[2:]
    if len(to_hex) % 2:
        to_hex = "0" + to_hex
    return bytes.fromhex(to_hex)


def encode_to_base64url(data: bytes) -> str:
    return base64.urlsafe_b64encode(data).decode().rstrip("=")


def encode_from_int_str(data: str) -> str:
    return encode_to_base64url(encode_int_str_to_hex_bytes(data))


def encode_from_int_to_little_endian_f2m(data: int, extension: int) -> str:
    data = bin(data)[2:]
    data = "0" * (extension - len(data)) + data
    data = data[::-1]
    bytes_ = []
    for i in range(0, len(data), 8):
        byte = data[i:i+8]
        byte = int(byte[::-1], 2)
        bytes_.append(byte)
    return encode_to_base64url(bytes(bytes_))


def encode_solution(solution: dict) -> dict:
    for key in solution.keys():
        if key == "modp":
            solution[key]["public"] = encode_from_int_str(solution[key]["public"])
            solution[key]["shared"] = encode_from_int_str(solution[key]["shared"])
        elif key == "f2m":
            extension = solution[key]["extension"]
            solution[key]["public"] = encode_from_int_to_little_endian_f2m(solution[key]["public"], extension)
            solution[key]["shared"] = encode_from_int_to_little_endian_f2m(solution[key]["shared"], extension)
            del solution["f2m"]["extension"]
        elif key == "fpk":
            encoded_public = [
                encode_from_int_str(val) for val in solution[key]["public"]
            ]
            solution[key]["public"] = encoded_public
            encoded_shared = [
                encode_from_int_str(val) for val in solution[key]["shared"]
            ]
            solution[key]["shared"] = encoded_shared
    return solution


def submit_solution(solution: dict, submission_id: int) -> dict:
    url = f"https://crypto24.random-oracle.xyz/submit/list2/{submission_id}/solution"
    response = requests.post(url, json=solution)
    return response.json()


def argparser():
    parser = ArgumentParser(description="Submit challenge solution")
    parser.add_argument("--solution-path", type=str, required=True, help="Path to the solution file")
    parser.add_argument("--submission-id", type=int, required=True, help="Submission ID")
    return parser.parse_args()


if __name__ == "__main__":
    args = argparser()
    with open(args.solution_path, "r") as f:
        solution = json.load(f)
    solution = encode_solution(solution)
    print("Encoded solution:")
    print(json.dumps(solution, indent=4))
    response = submit_solution(solution, args.submission_id)
    print("Response:")
    print(json.dumps(response, indent=4))