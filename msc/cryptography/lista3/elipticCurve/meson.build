inc = include_directories('inc')
src_files = files('src/general.cpp')

eliptic_lib = static_library(
    'eliptic_curve',
    src_files,
    include_directories: inc,
    dependencies: [boost_dep, galois_dep],
)
eliptic_dep = declare_dependency(link_with: eliptic_lib, include_directories: inc)

test_files = files('test/general.cpp')
test_exec = executable(
    'eliptic_curve_test',
    test_files,
    dependencies: [eliptic_dep, boost_dep, gtest_dep, galois_dep],
)

test('galois fields', test_exec)