FROM apache/activemq-artemis:2.44.0-alpine

COPY broker.xml /opt/artemis-config/broker.xml
COPY --chmod=755 entrypoint.sh /entrypoint.sh

ENTRYPOINT ["/entrypoint.sh"]
