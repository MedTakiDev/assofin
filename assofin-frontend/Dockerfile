# syntax=docker/dockerfile:1
# check=skip=SecretsUsedInArgOrEnv
#
# The skipped check: NG_APP_PRIMEUI_LICENSE_KEY looks like a secret to Docker, but it is public: it
# ends up in the JavaScript every visitor downloads (README, "Environment variables"). No secret is
# ever a build argument here.
#
# The front end's image (OPS-01): the production build, served by nginx, which also forwards /api/
# to the back end, so the browser sees one origin. Build from assofin-frontend/:
#   docker build -t assofin-frontend .
# Run (API_UPSTREAM: the back end's origin, as the container reaches it):
#   docker run -p 8080:8080 -e API_UPSTREAM=http://backend:8080 assofin-frontend
#
# Images pinned by digest, as in CI: a tag can be moved by its owner.

# --- Build: the version in .nvmrc ----------------------------------------------------------------
FROM node:22.22.3-alpine@sha256:e58326d0d441090181ac150dc2078d3e2cf6a0d42e809aebba3ef5880935ffdd AS build
WORKDIR /app
# npm ci would run the "prepare" script, which installs the git hook: not wanted in an image.
ENV HUSKY=0

# Dependencies first: this layer is reused while package-lock.json doesn't change.
COPY package.json package-lock.json ./
RUN --mount=type=cache,target=/root/.npm npm ci --no-audit --no-fund

COPY . .

# The NG_APP_* settings are written into the JavaScript at build time (README, "Environment
# variables"), so they are build arguments: --build-arg NG_APP_LOG_LEVEL=error. Public values only:
# whatever is set here is readable by anyone who loads the app.
ARG NG_APP_API_BASE_URL=""
ARG NG_APP_API_TIMEOUT=""
ARG NG_APP_LOG_LEVEL=""
ARG NG_APP_PRIMEUI_LICENSE_KEY=""
RUN npx ng build --configuration production

# --- Runtime: nginx as an unprivileged user (uid 101), listening on 8080 --------------------------
FROM nginxinc/nginx-unprivileged:1.30.6-alpine@sha256:f5116ed4606f3eb015dd4a8e28cb9b351476dc0ad4bc6e9f93b19cec130cdf03

COPY nginx/security-headers.conf /etc/nginx/snippets/security-headers.conf
COPY nginx/default.conf.template /etc/nginx/templates/default.conf.template
COPY --chmod=0755 nginx/05-check-api-upstream.sh /docker-entrypoint.d/05-check-api-upstream.sh
COPY --from=build /app/dist/assofin-frontend/browser /usr/share/nginx/html

USER 101:101
EXPOSE 8080
HEALTHCHECK --interval=15s --timeout=3s --start-period=10s --retries=3 \
    CMD wget -q -O /dev/null http://127.0.0.1:8080/healthz || exit 1
