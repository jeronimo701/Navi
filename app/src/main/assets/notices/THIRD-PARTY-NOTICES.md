# Third-party materials and attribution

The root MIT license applies to the original Navi software and documentation
only. Third-party components retain their own licenses. It does not grant
rights to third-party marks, certificates, fonts or artwork.

| Component | Version | License and provenance |
| --- | --- | --- |
| Brave adblock-rust | 0.13.6 | MPL-2.0; https://github.com/brave/adblock-rust/tree/v0.13.6 |
| Native Rust dependencies | exact Cargo.lock | notices and corresponding MPL-covered source crates inside `third_party/brave/WebShelf-BraveNative-0.13.6-arm64-verified.zip`; additional notices in `WebShelf-BraveNative-license-supplement.zip` |
| ZXing Core | 3.5.3 | Apache-2.0; https://github.com/zxing/zxing/tree/zxing-3.5.3; Maven original source JAR in `third_party/zxing` |
| AndroidX WebKit | 1.16.0 | Apache-2.0; https://developer.android.com/jetpack/androidx/releases/webkit |
| AndroidX Core / Annotation | pinned transitive dependency versions | Apache-2.0; https://github.com/androidx/androidx |
| Chromium boundary interfaces | from WebKit AAR | Chromium BSD-style notices, included in official AndroidX source distribution; exact notice included in this package |
| Kotlin stdlib | 2.1.20 | Apache-2.0, JetBrains |
| JSpecify | 1.0.0 | Apache-2.0 |
| Ubuntu / Ubuntu Mono | original bundled fonts | Ubuntu Font Licence 1.0; Canonical / Dalton Maag, original Google Fonts assets; `app/src/main/assets/fonts/UFL.txt` |
| Official public RSA CA certificates | official root and issuer 2024 | Independently verified public trust material, **not MIT**; hashes/sources in `third_party/certificates/README.md`. |
| Navi launcher artwork | original app artwork | Not covered by software's MIT grant. Site names belong to their respective owners; no affiliation implied. |

The public ARM64 native binary is accompanied by exact JNI source, Cargo.lock,
the original MPL source packages and license notices, rather than a
claim that third-party Rust code is MIT. Its SHA-256 is
`8ed5a5929a039f3d2fc066f750da3c7f0299791c76cf8404a201d7978f310577`.

## Scripts and lists

The small bundled DOM examples are original project code, not copies of
third-party scripts linked in the catalog. References to GreasyFork,
Best Price userscript and POScenter Files are links only; their own
terms apply. POScenter Files release 1.1.1 has a personal-use license:
its script is neither included nor installed automatically by the public
Navi APK/source. A licensed user can review and manually import the
original file via the script catalog. Existing local user scripts are
not deleted by upgrading.

Advertising subscription lists are URL references downloaded at the
user's explicit request; list bodies are not shipped. Individual
subscription licenses and content are governed by their upstream
publishers. No external scriptlets or untrusted code are executed from
the filter lists.

Public Suffix List data embedded via Rust crate `psl 2.1.282` (Mozilla
Public Suffix List, MPL-2.0): https://publicsuffix.org/list/public_suffix_list.dat ;
corresponding exact generated crate source:
https://static.crates.io/crates/psl/psl-2.1.282.crate
(SHA-256 `0bf7811e8f288c4e51712d00e1955e7eae0088155411f0c546bef88d11d00485`,
from Cargo.lock). MPL-2.0 text included in the Brave native archive.

SeaHash 4.1.0: the original published crate contains no LICENSE file but declares MIT and names its authors. Exact source SHA matches Cargo.lock. The supplemental SeaHash-4.1.0-MIT-attribution.txt records the upstream declaration, Debian copyright metadata, and standard MIT text, explicitly not a purported original upstream license file. See third_party/brave/notices/ and APK notices.

Chromium support-library boundary interfaces inside AndroidX WebKit:
The Chromium Authors, BSD-3-Clause. Canonical license (verified Git blob
2249a28657f86c645f8978b75babc1bd52aca318):
https://chromium.googlesource.com/chromium/src/+/main/LICENSE .
AndroidX mirror source: https://android.googlesource.com/platform/external/webview_support_interfaces/ .
Exact text: app/src/main/assets/notices/Chromium-BSD-3-Clause-LICENSE.txt.

Native privacy: 133 exact equal-length compiler-embedded local user-directory substrings in read-only .rodata were anonymized. All bytes outside that string region are unchanged; reversing substitutions matches the original verified build SHA-256 91075653f9f9c7e509cdaa99e132cf103dfe14c4f011a2812d5c8125f393f278. See BUILD-TEST.md.
