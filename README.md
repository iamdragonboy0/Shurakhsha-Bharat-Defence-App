# Shurakhsha Bharat Defence
Early stage (0.2.0): an offline link checker for Android. No permissions, accounts, ads or network access.
It flags warning signs only and cannot prove a link is safe.

## Layout
- `app/` Compose screen (presentation)
- `domain/` link rules and use case (pure Kotlin)
- `data/` local history storage
- `website/` Next.js site
- `ci/` workflows, to be copied into `.github/workflows/`

See [build and release](docs/BUILD.md), [security](SECURITY.md), [privacy](PRIVACY.md), [responsible use](RESPONSIBLE_USE.md) and [issues](ISSUES.md).
