inc = include_directories('inc')
lib_src = files(['src/check.c', 'src/md5.c'])

lib = static_library('check_lib', lib_src, include_directories: inc)

# pcg_lib = dependency('pcg_c', required: true)
omp_dep = dependency('openMP')
exec = executable('zad3', ['src/main.c'], include_directories:[inc], link_with: [lib], dependencies:[pcg_c, omp_dep])