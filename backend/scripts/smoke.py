"""
Prova rápida com os Encontros de pé, o MySQL e o RabbitMQ de verdade.
Uma inscrição vira mensagem, a resposta da Locadora traz o carro,
e uma mensagem estragada termina na fila de erros depois de três tentativas.
"""
import json
import time
import urllib.error
import urllib.request
import uuid

import pika

API = "http://localhost:3004"


def until(what, test, seconds=60):
    for _ in range(seconds * 2):
        try:
            if test():
                return print("ok:", what)
        except (urllib.error.URLError, ConnectionError):
            pass
        time.sleep(0.5)
    raise SystemExit(f"não aconteceu: {what}")


def call(path, method="GET", body=None):
    request = urllib.request.Request(API + path, method=method, headers={"Content-Type": "application/json"}, data=json.dumps(body).encode() if body else None)
    with urllib.request.urlopen(request) as answer:
        return json.loads(answer.read() or "null")


until("os Encontros subiram", lambda: call("/actuator/health/readiness")["status"] == "UP")

channel = pika.BlockingConnection(pika.ConnectionParameters("localhost")).channel()
spy = channel.queue_declare("", exclusive=True).method.queue
until("os Encontros declararam as filas", lambda: channel.queue_declare("meets.inbox", passive=True))
channel.queue_bind(spy, "garage.events", "registration.*")
received = []


def publish(kind, data):
    channel.basic_publish("garage.events", kind, json.dumps({
        "specversion": "1.0", "id": str(uuid.uuid4()), "source": "/garagem/rental", "type": kind,
        "time": "2026-12-22T15:00:00.000Z", "datacontenttype": "application/json", "correlationid": "prova", "data": data}))


def arrived(kind):
    frame, _, body = channel.basic_get(spy, auto_ack=True)
    if frame is not None:
        received.append(json.loads(body))
    return any(message["type"] == kind for message in received)


event = call("/events")[0]
ticket = call(f"/events/{event['id']}/registrations", "POST", {"attendeeName": "Marina", "email": "marina@email.com", "needsCar": True, "preferredCategory": "coupe"})
assert ticket["status"] == "WAITING_CAR" and ticket["event"]["registrations"] == event["registrations"] + 1, ticket
until("a inscrição virou mensagem", lambda: arrived("registration.created"))

publish("car.reserved", {"registrationId": ticket["id"], "licensePlateId": "YZA-3456", "carName": "Maverick", "date": event["eventDate"][:10]})
until("a resposta trouxe o carro", lambda: (call(f"/registrations/{ticket['id']}")["car"] or {}).get("name") == "Maverick")

call(f"/registrations/{ticket['id']}", "DELETE")
until("a desistência virou mensagem", lambda: arrived("registration.cancelled"))

publish("car.reserved", {"registrationId": "estragado"})
until("a mensagem estragada foi para a fila de erros",
      lambda: channel.queue_declare("meets.dead", passive=True).method.message_count == 1)
print("Tudo certo.")
