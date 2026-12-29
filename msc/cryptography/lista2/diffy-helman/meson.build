inc = include_directories('inc')

src_files = files('src/bin.cpp', 'src/int.cpp', 'src/pol.cpp')

diffy_lib = static_library(
    'diffyHelman',
    src_files,
    include_directories: inc,
    dependencies: [boost_dep, galois_dep],
)

diffy_dep = declare_dependency(link_with: diffy_lib, include_directories: inc)

test_files = files('test/bin.cpp', 'test/int.cpp', 'test/pol.cpp')
test_exec = executable(
    'diffyhelman_test',
    test_files,
    dependencies: [diffy_dep, gtest_dep, boost_dep, galois_dep],
)