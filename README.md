# 🏁 Encontros da Garagem Coruja

[![CI](https://github.com/GabrielCoruja/garagem-encontros/actions/workflows/ci.yml/badge.svg)](https://github.com/GabrielCoruja/garagem-encontros/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java_21-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot_4.2-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Angular](https://img.shields.io/badge/Angular_21-DD0031?style=flat-square&logo=angular&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL_8.4-4479A1?style=flat-square&logo=mysql&logoColor=white)
![RabbitMQ](https://img.shields.io/badge/RabbitMQ_4-FF6600?style=flat-square&logo=rabbitmq&logoColor=white)

Track day, arrancada, passeio e exposição. A temporada é um circuito, cada parada é um encontro e um carro percorre a pista até a data escolhida.

Encontros é um dos quatro sistemas da [Garagem Coruja](https://github.com/GabrielCoruja/GabrielCoruja.github.io/tree/main/garagem-central). Cada um tem o próprio servidor e o próprio banco, e eles só conversam por mensagens no RabbitMQ.

**Abra a demonstração: https://gabrielcoruja.github.io/garagem-encontros/**

Ela roda sem instalar nada, com os quatro back-ends simulados no navegador.

**Quer tentar quebrar?** O [desafio](https://gabrielcoruja.github.io/garagem-encontros/?desafio) é este: entre em um encontro lotado.

![Temporada desenhada como um circuito, com um painel de LED no centro anunciando o próximo encontro](docs/tela.webp)

## O que ele faz

- **Temporada:** os encontros aparecem no circuito, em ordem de data, com filtro por tipo.
- **Vagas à vista:** o painel de LED acende um ponto para cada inscrito. Encontro lotado não aceita mais ninguém.
- **Credencial:** ela se forma enquanto a pessoa digita o nome e fica guardada no navegador.
- **Carro para quem não tem:** a inscrição pode pedir um carro da Locadora. A credencial muda quando ela responde.
- **Mudança de planos:** desistir solta a vaga e o carro. Se o encontro muda de data, o carro é pedido de novo para o dia certo.
- **Cadastro:** criar, editar e tirar encontros da temporada.

## Como ele conversa com os outros

| Mensagem | Direção | O que acontece |
| :-- | :-- | :-- |
| `registration.created` | sai para a Locadora | Alguém vai a um encontro e pode precisar de carro |
| `registration.cancelled` | sai para a Locadora | O carro reservado pode ser solto |
| `car.reserved`, `car.unavailable` | chegam da Locadora | O carro está separado, ou não há um livre |

- **Caixa de saída:** a mensagem é gravada no banco junto com a inscrição e só depois vai para o RabbitMQ. Se ele cair, as inscrições continuam.
- **Caixa de entrada:** o número de cada mensagem lida fica anotado, então a segunda cópia não faz nada.
- **Resposta atrasada:** se a pessoa desistiu enquanto a Locadora respondia, o carro que chegou tarde é devolvido. Se o encontro mudou de data, a resposta sobre o dia antigo é ignorada.
- **Fila de erros:** três tentativas, com 5 segundos entre elas. Depois a mensagem vai para `meets.dead` e as outras seguem.

O formato das mensagens é o [CloudEvents](https://cloudevents.io/), e os testes conferem cada uma com o contrato que fica na central.

## Rodar na sua máquina

Com Docker:

```sh
git clone https://github.com/GabrielCoruja/garagem-encontros.git
cd garagem-encontros
docker compose up --build
```

| Endereço | O que é |
| :-- | :-- |
| http://localhost:8084 | Tela |
| http://localhost:3004 | API |
| http://localhost:3004/swagger-ui/index.html | Documentação da API |
| http://localhost:15672 | Painel do RabbitMQ (guest, guest) |

Só com os Encontros no ar, os pedidos de carro ficam esperando a Locadora. Para ver a conversa inteira, use a [central](https://github.com/GabrielCoruja/GabrielCoruja.github.io/tree/main/garagem-central), que sobe os quatro sistemas juntos.

<details>
  <summary>Sem Docker, com banco na memória</summary>

Com Java 21 e Node.js 22 ou mais novo. O RabbitMQ é opcional: sem ele, as mensagens esperam no banco.

```sh
cd backend
./mvnw spring-boot:run   # http://localhost:3004
```

```sh
cd frontend
npx npm@11 ci
npm start                # http://localhost:4200, em demonstração
```

Para a tela usar a API, coloque o endereço dela em `frontend/public/config.js`.

</details>

## API

| Método | Rota | O que faz |
| :-- | :-- | :-- |
| `GET` | `/events` e `/events/{id}` | Encontros, com vagas e inscritos |
| `POST` `PUT` `DELETE` | `/events/{id}` | Cadastro de encontros |
| `GET` `POST` `PUT` `DELETE` | `/categories/{id}` | Tipos de encontro |
| `POST` | `/events/{id}/registrations` | Inscreve alguém: `{ attendeeName, email, needsCar, preferredCategory }` |
| `GET` | `/registrations/{id}` | Situação da inscrição e o carro separado |
| `DELETE` | `/registrations/{id}` | Desiste da inscrição |
| `GET` | `/stream` | Avisa a tela quando algo muda (SSE) |

O arquivo [`backend/Insomnia.json`](backend/Insomnia.json) traz todas as rotas prontas para testar.

## Por dentro

```
backend/src/main/java/com/gabriel/meets/
├── controller/   # rotas, dados de entrada e saída e tratamento de erros
├── service/      # encontros, tipos e inscrições
├── messaging/    # caixa de saída, caixa de entrada e filas do RabbitMQ
├── entity/ e repository/
└── stream/       # aviso para as telas abertas
frontend/src/app/
├── circuit/      # a pista, as paradas e o carro que anda por elas
├── poster/       # o painel de LED
├── pass/         # inscrição e credencial
├── cars/         # os carros desenhados em SVG
└── editor/       # cadastro de encontros
```

- **Duas pessoas não ocupam a última vaga.** A linha do encontro fica travada no banco enquanto a inscrição é gravada.
- **As paradas se ajeitam sozinhas.** Elas são distribuídas pela pista conforme a quantidade de encontros.
- **A tela é Angular sem Zone.js**, com signals. O navegador só redesenha o que mudou.

## Testes

```sh
cd backend && ./mvnw verify
cd frontend && npm test
```

O primeiro comando roda também o Checkstyle, com o estilo do Google para Java. A cada push, o GitHub Actions repete os dois e liga a API com MySQL e RabbitMQ de verdade.

## História

O projeto nasceu como Eventos Culturais, um cadastro de eventos com Spring Boot e Angular. Esta versão trocou o tema e ganhou inscrições, vagas, carro alugado e a ligação com os outros três sistemas.

## Licença

MIT. Veja [LICENSE](LICENSE).

Feito por [Gabriel Dalseco](https://www.linkedin.com/in/gabrieldalseco/).
