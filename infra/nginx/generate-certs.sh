#!/bin/sh
set -e
CERT_DIR=/etc/nginx/certs
mkdir -p "$CERT_DIR"
if [ ! -f "$CERT_DIR/fullchain.pem" ] || [ ! -f "$CERT_DIR/privkey.pem" ]; then
    echo "Generating self-signed TLS certificate for FoodExpress HTTPS entrypoint (S-13)..."
    openssl req -x509 -nodes -days 365 -newkey rsa:2048 \
        -keyout "$CERT_DIR/privkey.pem" \
        -out "$CERT_DIR/fullchain.pem" \
        -subj "/C=MA/ST=Fes-Meknes/L=Meknes/O=ENSAM/OU=FoodExpress/CN=localhost"
fi
exec nginx -g "daemon off;"
