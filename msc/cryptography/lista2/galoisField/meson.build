inc = include_directories('inc')
src_files = files('src/binary.cpp', 'src/polynomial.cpp')

galois_lib = static_library('galoisField', src_files, include_directories: inc, dependencies: boost_dep)
galois_dep = declare_dependency(link_with: galois_lib, include_directories: inc)

test_files = files('test/integer.cpp', 'test/binary.cpp', 'test/polynomial.cpp')
test_exec = executable('galois_field_test', test_files, dependencies:[galois_dep, boost_dep, gtest_dep])

test('galois fields', test_exec)
