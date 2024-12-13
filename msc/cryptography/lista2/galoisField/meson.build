inc = include_directories('inc')
src_files = files('src/binary.cpp', 'src/polynomial.cpp')

boost = dependency('boost')
galois_lib = static_library('galoisField', src_files, include_directories: inc, dependencies: boost)
galois_dep = declare_dependency(link_with: galois_lib, include_directories: inc)