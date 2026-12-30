# university-courses

## Disclaimer
This repository and the description below was created and curated by an AI agent from my historical, handcrafted, repositories that I created during my 5y studies at Wrocław University of Science and Technology. There are some repositories, notably my Engineer and Master Thesis that I excluded from here and maintain in my private repository. Some of the data had to be stripped from the included repositories (e.g. Lecturer's assignment contents). There are multiple License files scattered here and there. Most of the code should still compile and work, although some test data might have been deleted during for the above mentioned reasons.

I decided too keep this for sentiment and because some students might need it someday, although nowadays AI writes better code than I was back then :)

## AI's glorious markdown starts here

Coursework from my studies at Wrocław University of Science and Technology (PWr),
Algorithmic Computer Science — consolidated from 44 separate repositories into one,
with commit history retained for the included coursework.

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
  paro/                            PARO                                    lista 1
  technologie-programowania/       Technologie Programowania               lista 1–2
  technologie-sieciowe/            Technologie Sieciowe                    lista 2, 3, 5
  aplikacje-mobilne/               Aplikacje Mobilne
  metody-optymalizacji-dyskretnej/ Metody Optymalizacji Dyskretnej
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

- **Private archive.** Group assignments, Nowoczesne Technologie WWW (`nowoczesne_www`)
  and the PARO STL assignment (`paro2022-stl`) are preserved with their original contents
  and history in [university-courses-archive](https://github.com/norbert791/university-courses-archive).
  The two latter courses include supplied teaching material whose redistribution status
  has not been established. Their directories were removed from every branch and all history here.
- **Previously identified instructor material.** Course skeletons, training projects and
  supplied test suites identified during the earlier consolidation were removed from this repo.
- **Teaching notebooks and lecture projects.** UMSI notebooks combine supplied lab material
  with completed solutions; their complete historical versions are preserved in the private
  archive. Standalone UMSI solution scripts remain here. The Mobile Applications
  `Wyklad1Java` and `Wyklad1Kotlin` projects, including duplicate copies, are also archived
  privately. These materials were removed from all branches and history here.
- **WSI images.** Photographic inputs, converted copies and image plots were removed from
  all branches and history. Supply local image inputs when running the relevant exercises.
- **Document test inputs.** PDF and DOCX files from `Kodowanie-arytmetyczne` and
  `Kodowanie-uniwersalne` were stripped from every branch and all history because their
  redistribution status had not been established.
- **Build output, caches, models and test clutter.** Stripped from all history: compiled
  artifacts (`.class`, `.jar`, `.war`, `.o`, `.obj`, `.exe`, `.dll`, `.so`, `.pyc`, and
  extensionless ELF/Mach-O executables), static archives (`.a`), `target/`, `CMakeFiles/`
  and `cmake-build-debug/` trees, CMake-generated `Makefile`, `cmake_install.cmake`,
  `CMakeCache.txt` and `.cmake/` API output, gnatmake `.objs/` output, `.svn` metadata,
  Valgrind core dumps, a committed Python virtualenv, saved ML models and checkpoints
  (`.h5` and SavedModel trees), TensorBoard logs (`umsi/lista4/logs/`), clangd index
  caches (`.cache/clangd/`), OS/editor trash (`.DS_Store`, `.kate-swp`), the duplicate
  `Hangman.tar.gz` archive, and unverified `.tga` test images from `kwantyzacja-wektorowa`.
  Hand-written makefiles were kept.

Third-party libraries that were vendored into assignments (libtga)
and public research datasets (MovieLens, SMS Spam Collection, Fashion-MNIST and
Project Gutenberg texts) are kept with their original licence files intact.
Fashion-MNIST includes the upstream Zalando copyright and MIT permission notice
alongside the data, including in historical commits containing the dataset.
