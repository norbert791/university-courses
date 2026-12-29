project(
    'crypto-1',
    'c',
    version: '1.0',
    default_options: ['warning_level=3', 'cpp_std=c99'],
)

inc = include_directories('include')

# generate filename

sources = []
foreach type : ['advance', 'output', 'rngs']
    foreach size : ['8', '16', '32', '64', '128']
        sources += ['src/pcg-@0@-@1@.c'.format(type, size)]
    endforeach
endforeach

sources += ['src/pcg-global-32.c', 'src/pcg-global-64.c']

sources = files(sources)

lib = static_library('libpcg_random', sources, include_directories: inc)
pcg_c = declare_dependency(include_directories:inc, link_with: lib)

