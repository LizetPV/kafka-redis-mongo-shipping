# 🚚 Kafka Logistics Infra

Infraestructura de mensajería para la **orquestación de envíos logísticos** utilizando **Kafka, Schema Registry, MongoDB, Redis y Kafka UI**.

Este proyecto corresponde a un **caso práctico** donde se simula el flujo de datos de eventos logísticos entre productores y consumidores.

---

## 🛠️ Tecnologías utilizadas

- **Apache Kafka** (Confluent 7.6.1)  
- **Zookeeper**  
- **Schema Registry**  
- **Kafka UI** (Provectus Labs)  
- **MongoDB 7**  
- **Redis 7**  
- **Docker Compose**  

---

## 📂 Estructura del proyecto

├─ infra/
│ ├─ docker-compose.yml
│ ├─ schema-simple.avsc # Schema Avro de ShipmentEvent
│ ├─ msg.json # Mensaje de prueba para producir en Kafka
│ └─ README.md # Este archivo
├─ dispatch-orchestrator-consumer/ # Consumidor Kafka → MongoDB/Redis
├─ shipping-ops-producer/ # Productor de eventos

yaml

---

## 🚀 Puesta en marcha

### 1. Clonar el repositorio
```bash
git clone https://github.com/LizetPV/kafka-redis-mongo-shipping.git
cd kafka-redis-mongo-shipping/infra
2. Levantar los contenedores
bash
Copiar código
docker compose up -d
3. Verificar servicios activos
bash
Copiar código
docker compose ps
Servicios esperados:

kafka

zookeeper

schema-registry

kafka-ui (http://localhost:8082)

mongo

redis

shipping-ops-producer

dispatch-orchestrator-consumer

📸 Evidencia:

📑 Definición del Schema Avro
Archivo: schema-simple.avsc

json
{
  "type": "record",
  "name": "ShipmentEvent",
  "namespace": "com.ntt.avro",
  "fields": [
    {"name":"shipmentId","type":"string"},
    {"name":"orderId","type":"string"},
    {"name":"customerId","type":"string"},
    {"name":"address","type":"string"},
    {"name":"city","type":"string"},
    {"name":"postalCode","type":"string"},
    {"name":"serviceLevel","type":"string"},
    {"name":"requestedAt","type":"long"},
    {"name":"attempt","type":"int"},
    {"name":"correlationId","type":"string"},
    {"name":"status","type":"string"}
  ]
}
📸 Evidencia:

📤 Producción de mensajes en Kafka
Archivo de prueba: msg.json

json
{
  "shipmentId":"SHP-003",
  "orderId":"ORD-1003",
  "customerId":"CUS-88",
  "address":"Av. Grau 456",
  "city":"Lima",
  "postalCode":"15002",
  "serviceLevel":"STANDARD",
  "requestedAt":1728000000000,
  "attempt":1,
  "correlationId":"abc-789",
  "status":"NEW"
}
Comando de producción:

bash
docker compose exec -T schema-registry bash -lc \
  'cat /tmp/msg.json | kafka-avro-console-producer \
    --bootstrap-server kafka:9092 \
    --topic logistics.shipments.v1 \
    --property schema.registry.url=http://schema-registry:8081 \
    --property value.schema="$(tr -d "\r\n" < /tmp/schema.avsc)"'
📸 Evidencia Kafka UI:

📥 Consumo de mensajes en Kafka
bash
docker compose exec -T schema-registry bash -lc \
  'kafka-avro-console-consumer \
    --bootstrap-server kafka:9092 \
    --topic logistics.shipments.v1 \
    --from-beginning \
    --max-messages 3 \
    --property schema.registry.url=http://schema-registry:8081'
📸 Evidencia de consumo:

🗄️ Verificación en MongoDB
bash
docker compose exec mongo mongosh --quiet --eval \
  "db.getSiblingDB('shipmentsdb').shipments_queue.find().sort({receivedAt:-1}).limit(3).toArray()"
📌 Ejemplo de documento insertado:

json
{
  "_id": "SHP-003",
  "orderId": "ORD-1003",
  "customerId": "CUS-88",
  "address": "Av. Grau 456",
  "city": "Lima",
  "postalCode": "15002",
  "serviceLevel": "STANDARD",
  "status": "QUEUED",
  "correlationId": "abc-789",
  "requestedAt": 1728000000000,
  "receivedAt": 1758681470727,
  "attempt": 1,
  "_class": "com.ntt.dispatch_orchestrator_consumer.model.ShipmentDoc"
}
📸 Evidencia Mongo:

⚡ Redis como caché
1. Inserción manual
bash

docker compose exec redis redis-cli set shipment:SHP-003 '{"shipmentId":"SHP-003","status":"QUEUED"}'
2. Verificación
bash
docker compose exec redis redis-cli get shipment:SHP-003
📌 Resultado:

swift
"{\"shipmentId\":\"SHP-003\",\"status\":\"QUEUED\"}"
📸 Evidencia Redis:

📊 Resumen de validaciones
✅ Kafka UI funcionando en http://localhost:8082

✅ MongoDB almacena documentos en shipments_queue

✅ Redis guarda snapshots de shipments

✅ Productor y consumidor funcionando correctamente con ShipmentEvent

👩‍💻 Autora
Yesenia Peche Vergaray
📌 Proyecto académico – Caso práctico de mensajería con Kafka, MongoDB y Redis.
