#!/bin/sh
set -e

REAL_ENTRYPOINT="/docker-run.sh"
INSTANCE_BIN="/var/lib/artemis-instance/bin/artemis"
OVERRIDE="/opt/artemis-config/broker.xml"
DEST="/var/lib/artemis-instance/etc/broker.xml"

BOOTSTRAP_XML="/var/lib/artemis-instance/etc/bootstrap.xml"

if [ ! -f "$BOOTSTRAP_XML" ]; then
    "$REAL_ENTRYPOINT" &
    INIT_PID=$!
    echo "Waiting for instance creation..."
    until [ -f "$BOOTSTRAP_XML" ]; do sleep 0.5; done
    kill $INIT_PID 2>/dev/null
    wait $INIT_PID 2>/dev/null || true
fi

echo "Applying broker.xml override..."
cp "$OVERRIDE" "$DEST"

exec /var/lib/artemis-instance/bin/artemis run
