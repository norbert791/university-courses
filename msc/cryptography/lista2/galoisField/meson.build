inc = include_directories('inc')
src_files = files('src/polynomial.cpp', 'src/binary.cpp')

boost = dependency('boost')
lib = static_library('galoisField', src_files, include_directories: inc, dependencies: boost)