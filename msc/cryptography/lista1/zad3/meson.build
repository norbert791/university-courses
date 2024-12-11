inc = include_directories('inc')
lib_src = files(['src/check.c', 'src/md5.c'])

omp_dep = dependency('openMP')
lib = static_library('check_lib', lib_src, include_directories: inc, dependencies: [omp_dep])

exec = executable('zad3', ['src/main.cu'], include_directories: [inc], link_with: [lib], dependencies: [pcg_c, omp_dep])