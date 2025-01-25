project(
    'crypto-lista2',
    'cpp',
    version: '0.1',
    default_options: ['warning_level=3', 'cpp_std=c++20'],
)

boost_dep = dependency('boost')
gtest_dep = dependency('gtest', main: true)

subdir('galoisField')
subdir('elipticCurve')
subdir('diffy-helman')

main_int = executable('main_int', files('main_int.cpp'), dependencies: [boost_dep, galois_dep])
main_bin = executable('main_bin', files('main_bin.cpp'), dependencies: [boost_dep, galois_dep])