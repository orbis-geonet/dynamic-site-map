# dynamic-site-map

**The SEO sitemap generator of an Orbis deployment.**

A Java Spring Boot background service that keeps the whole Orbis map indexable by search engines: it walks the tribes, places, posts, and users in MongoDB and publishes paginated XML sitemaps to a Google Cloud Storage bucket, regenerating them on a schedule as content changes.

## Why it exists

Orbis content is dynamic — tribes, places, posts, and users are created constantly — and far too numerous for a static sitemap file. Search engines only index what they can discover, so this service regenerates the sitemaps in the background, in parallel, chunked into files that stay within sitemap size limits.

## How it works

- Each entity type maps to a public URL template (`https://orbis.social/place/{key}`, `/group/{key}`, `/post/{key}`, `/user/{key}` — `LinksTemplate`).
- A scheduled job runs every `job-delay-min` minutes, but a type is only regenerated once per `create-site-map-delay-days` (in-memory throttle). The job currently regenerates `PLACES` only; other types run via the manual endpoint.
- Per run: old sitemap files of that type are deleted from the bucket, entity keys are paged out of MongoDB (`max-row-per-request` per query), and URLs are written into numbered files of at most `max-row-per-file` rows (`places-0-sitemap.xml`, `places-1-sitemap.xml`, …) using [sitemapgen4j](https://github.com/dfabulich/sitemapgen4j). Files are generated in parallel (one thread per CPU core, 5 retries each) and uploaded to the bucket's `sitemap/` folder.
- `POST /api/v1/site-map?type=GROUPS|PLACES|POSTS|USERS` triggers a type manually.

## Configuration

`application.yaml` base + `prod` profile; MongoDB and GCS are configured per environment.

| Property | Default | Description |
|---|---|---|
| `app.job-enabled` | `true` | Master switch for the scheduled job. |
| `app.job-delay-min` | `10` | Minutes between job runs. |
| `app.create-site-map-delay-days` | `5` | Minimum days between regenerations of a type. |
| `app.max-row-per-file` | `3000` | URLs per sitemap file. |
| `app.max-row-per-request` | `1000` | Entities per MongoDB page. |
| `google.storage.projectId` / `bucketName` | — | Target GCP project and bucket (`GOOGLE_PROJECT_ID`, `GOOGLE_BUCKET_NAME`). |
| `google.storage.credential-path` | `secrets/company-credentials.json` | Service-account key path (`GOOGLE_CREDENTIALS_PATH`); see `secrets/README.md` — never committed. |

Clone operators: change `LinksTemplate.FIRST_LINK_PART` to your own domain.

## Run

```bash
cp .env.example .env          # fill in real values; see secrets/README.md for the GCP key
mvn spring-boot:run           # serves on port 8081
```

## License

AGPL-3.0 — see [LICENSE](LICENSE).
