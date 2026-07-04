# secrets/

This directory holds credentials that **must never be committed**. Everything here
is git-ignored except the `*.example` templates and this README (see the repo `.gitignore`).

## Required files

| File                       | What it is                                   | How to get it                                             |
|----------------------------|----------------------------------------------|-----------------------------------------------------------|
| `company-credentials.json` | GCP service-account key (Cloud Storage)      | GCP Console → IAM & Admin → Service Accounts → Keys → Add key |

Copy the template and fill in the real values:

```bash
cp secrets/company-credentials.json.example secrets/company-credentials.json
# then paste your real service-account key into it
```

## How the app finds them

`credential-path` in `application.yaml` defaults to `secrets/company-credentials.json`
but is overridable per-environment:

```bash
export GOOGLE_CREDENTIALS_PATH=/run/secrets/company-credentials.json
```

The loader (`FireStorageService`) resolves a filesystem path first, then falls back
to the classpath. In production, mount the key as a file and point
`GOOGLE_CREDENTIALS_PATH` at it — do **not** bake it into the image or JAR.

## If a key is ever committed

Rotate it immediately (the old value is compromised the moment it hits a public
remote — even if later deleted, it stays in git history and mirrors):

- **GCP key**: delete the key in the Console and generate a new one.
- **RSA key (`prk.rsa`)**: regenerate the keypair and re-issue anything signed with it.
