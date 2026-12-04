# 16 KB page-size compliance

Google Play requires apps targeting Android 15+ to support 16 KB memory
pages. Every native library for a 64-bit ABI must have ELF `LOAD` segments
aligned to at least `0x4000`, and uncompressed `.so` files in the APK must be
page aligned.

## Verified result

The final release AAB from the current `master` (built with test signing
material) contains the following libraries:

| ABI | Library | ELF class | `LOAD` alignment |
| --- | --- | --- | --- |
| arm64-v8a | `libandroidx.graphics.path.so` | ELF64 | `0x4000` |
| arm64-v8a | `libsqliteJni.so` | ELF64 | `0x4000` |
| x86_64 | `libandroidx.graphics.path.so` | ELF64 | `0x4000` |
| x86_64 | `libsqliteJni.so` | ELF64 | `0x4000` |

All 64-bit `LOAD` segments are aligned to `0x4000`. The 32-bit
`armeabi-v7a` and `x86` copies are also aligned to `0x4000`, but the
requirement and the CI check apply to 64-bit ABIs.

`zipalign -c -P 16 -v 4` on the release APK reports
`Verification successful`.

## CI check

The `android-16kb` job in `.github/workflows/ci.yml`:

1. Self-tests the ELF checker with aligned and under-aligned fixtures.
2. Creates an ephemeral, per-run test signing key. It is used only in this
   job and is never uploaded, committed or reused by the publishing job.
3. Builds `:androidApp:bundleRelease` and `:androidApp:assembleRelease`.
4. Verifies every 64-bit `.so` in the AAB has `LOAD` alignment `>= 0x4000`,
   and verifies the APK with `zipalign -c -P 16 -v 4`.

The job fails when the AAB contains no native libraries, contains no 64-bit
native libraries, has any under-aligned 64-bit `LOAD` segment, or fails the
zipalign check. It is separate from the `release` publishing job, which still
requires the real upload-key secrets. The hosted signed release remains
blocked until those secrets are configured; this validation does not weaken
or replace that signing check.

Run the same check locally after building the release artifacts:

```shell
ANDROID_HOME=/path/to/android-sdk \
  ./scripts/check-16kb-alignment.sh \
  androidApp/build/outputs/bundle/release/androidApp-release.aab \
  androidApp/build/outputs/apk/release/androidApp-release.apk
```
