# university-courses

Coursework from my studies at Wrocław University of Science and Technology (PWr),
Algorithmic Computer Science — consolidated from 46 separate repositories into one,
with full commit history preserved.

Commits span **2021-10-16 – 2026-12-29**. `git log -- <path>` shows the real history
of any individual assignment.

## Layout

```
bsc/
  aisd/                            Algorytmy i Struktury Danych            lista 2–5
  bazy-danych/                     Bazy Danych                             lista 4
  jftt/                            Języki Formalne i Techniki Translacji   lista 1–4
  jpp/                             Języki i Paradygmaty Programowania      lista 1–5
  kodowanie-i-kompresja-danych/    Kodowanie i Kompresja Danych            lista 1–7
  mps/                             Modele Probabilistyczne i Symulacje     lista 7
  obliczenia-naukowe/              Obliczenia Naukowe                      lista 1–5
  paro/                            PARO                                    lista 1, STL
  technologie-programowania/       Technologie Programowania               lista 1–2
  technologie-sieciowe/            Technologie Sieciowe                    lista 2, 3, 5
  aplikacje-mobilne/               Aplikacje Mobilne
  metody-optymalizacji-dyskretnej/ Metody Optymalizacji Dyskretnej
  nowoczesne-www/                  Nowoczesne Technologie WWW
  programowanie-wspolbiezne/       Programowanie Współbieżne
  wsi/                             Wstęp do Sztucznej Inteligencji
msc/
  algorithmics/                    Algorithmics
  big-data/                        Big Data
  cryptography/                    Cryptography
  distributed/                     Distributed Computing
  optimization-methods/            Optimization Methods
  umsi/                            Uczenie Maszynowe i Sztuczna Inteligencja
```

## Side branches

Work that never reached a default branch is kept under `archive/<original-repo>/<branch>`:

| Branch | Unique commits |
|---|---|
| `archive/cryptography/cuda` | 3 |
| `archive/technologie-sieciowe3/test` | 6 |
| `archive/aisd-lista4/test` | 1 |
| `archive/Sem3TP-lista2/altPath5` | 1 |
| `archive/Sem3TP-lista2/master` | 1 |
| `archive/Kodowanie-uniwersalne/test` | 1 |

## Not included

- **Group work.** Assignments co-authored with other students were left in their original
  repositories, so this repo contains only my own commits.
- **Instructor-provided material.** Course skeletons, training projects and supplied test
  suites distributed by teaching staff were removed rather than redistributed here.
- **Build output.** Stripped from all history: compiled artifacts (`.class`, `.jar`, `.war`,
  `.o`, `.obj`, `.exe`, `.dll`, `.so`, `.pyc`), static archives (`.a`), `target/`,
  `CMakeFiles/` and `cmake-build-debug/` trees, CMake-generated `Makefile`,
  `cmake_install.cmake`, `CMakeCache.txt` and `.cmake/` API output, gnatmake `.objs/`
  output, `.svn` metadata, Valgrind core dumps, a committed Python virtualenv, and three
  ~59 MB model checkpoints. Hand-written makefiles were kept.

A handful of extensionless compiled binaries predating these rules remain in the tree.

Third-party libraries that were vendored into assignments (googletest/googlemock, libtga)
and public research datasets (MovieLens, SMS Spam Collection, Project Gutenberg texts)
are kept with their original licence files intact.
