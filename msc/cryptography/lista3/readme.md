# Prerequisites

- Conan package manager
- Meson build system

# Setup
Run the following commands from top-level directory

1. `conan install . --output-folder=build --build=missing`
2. `cd build`
3. `meson setup --native-file conan_meson_native.ini .. meson-src`

# Setup linter
`ln -s build/meson-src/compile_commands.json compile_commands.json`

# Compilation

Run the following command from the build directory:
`meson compile -C meson-src`
