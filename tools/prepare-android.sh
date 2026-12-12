#!/usr/bin/env bash
# Prepara o que o app Android precisa e que não fica no Git:
#   1. libvox_ffi.so (Linux, sem strip): para os testes de contrato na JVM e para gerar os bindings;
#   2. libvox_ffi.so (arm64-v8a, release, alinhado a 16 KB): vai dentro do APK;
#   3. os bindings Kotlin do UniFFI.
# Requer: Rust (com o alvo aarch64-linux-android), cargo-ndk e o NDK (ANDROID_NDK_HOME).
set -euo pipefail

root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
bindings="$root/bindings"
app="$root/android/app"
platform="${ANDROID_PLATFORM:-26}"

cd "$bindings"

echo "==> libvox_ffi.so do Linux (testes e bindings)"
cargo build -p vox-ffi --locked

echo "==> libvox_ffi.so do Android (arm64-v8a, release)"
CARGO_TARGET_AARCH64_LINUX_ANDROID_RUSTFLAGS="-C link-arg=-Wl,-z,max-page-size=16384" \
  cargo ndk --platform "$platform" --target arm64-v8a --output-dir "$app/src/main/jniLibs" \
  build -p vox-ffi --release --locked

echo "==> bindings Kotlin"
rm -rf "$app/src/generated/kotlin"
cargo run -q -p uniffi-bindgen --locked -- generate \
  --library target/debug/libvox_ffi.so \
  --language kotlin --out-dir "$app/src/generated/kotlin" --no-format
test -s "$app/src/generated/kotlin/com/voxezra/ffi/vox_ffi.kt"

echo "Pronto."
