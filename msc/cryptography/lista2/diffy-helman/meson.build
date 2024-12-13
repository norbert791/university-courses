inc = include_directories('inc')

src_files = files('src/bin.cpp')

diffy_lib = static_library(
    'diffyHelman',
    src_files,
    include_directories: inc,
    dependencies: [boost, galois_dep],
)