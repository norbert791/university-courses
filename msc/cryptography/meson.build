project(
    'crypto-1',
    'c',
    version: '1.0',
    default_options: ['warning_level=3', 'cpp_std=c99'],
)

add_project_arguments('-DOMP_TARGET_OFFLOAD=MANDATORY', language : 'c')

sp = subproject('pcg-c')
pcg_c = sp.get_variable('pcg_c') 
subdir('zad2')
subdir('zad3')
subdir('cudatest')