#!/bin/sh
# Runs before the image's template step: stops the start with a clear message when API_UPSTREAM
# is missing or wrong, instead of nginx failing on a half-substituted line.
set -eu

case "${API_UPSTREAM:-}" in
    http://*|https://*) ;;
    *)
        echo "API_UPSTREAM must be the back end's origin, e.g. http://backend:8080 (got \"${API_UPSTREAM:-}\")." >&2
        exit 1
        ;;
esac

# Only an origin: a path here would make nginx rewrite every /api/... URL.
if printf '%s' "$API_UPSTREAM" | grep -Eq '^https?://[^/]+/.+'; then
    echo "API_UPSTREAM must have no path: the app calls /api/v1/... itself (got \"$API_UPSTREAM\")." >&2
    exit 1
fi
