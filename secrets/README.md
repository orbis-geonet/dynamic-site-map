# secrets/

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

In production, mount the key as a file and point
`GOOGLE_CREDENTIALS_PATH` at it — do **not** bake it into the image or JAR.
