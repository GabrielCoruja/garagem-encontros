create table categories (
  id   bigint      not null auto_increment primary key,
  name varchar(60) not null unique
);

create table events (
  id            bigint        not null auto_increment primary key,
  name          varchar(255)  not null,
  description   varchar(1000) not null,
  event_date    datetime(6)   not null,
  location      varchar(255)  not null,
  capacity      int           not null check (capacity > 0),
  -- a última barreira contra vaga vendida duas vezes é o próprio banco
  registrations int           not null,
  constraint places_available check (registrations between 0 and capacity)
);
create index events_agenda on events (event_date);

create table events_categories (
  event_id    bigint not null,
  category_id bigint not null,
  primary key (event_id, category_id),
  foreign key (event_id) references events (id),
  foreign key (category_id) references categories (id)
);

create table registrations (
  id                 varchar(36)  not null primary key,
  event_id           bigint       not null,
  attendee_name      varchar(255) not null,
  email              varchar(255) not null,
  needs_car          bit(1)       not null,
  preferred_category varchar(20),
  status             varchar(20)  not null,
  license_plate_id   varchar(20),
  car_name           varchar(60),
  reason             varchar(255),
  created_at         datetime(6)  not null,
  foreign key (event_id) references events (id)
);
create index registrations_of_event on registrations (event_id, email);

create table outbox (
  seq        bigint      not null auto_increment primary key,
  message_id varchar(64) not null unique,
  type       varchar(64) not null,
  payload    text        not null,
  sent_at    datetime(6)
);
create index outbox_waiting on outbox (sent_at, seq);

create table inbox (
  id          varchar(64) not null primary key,
  type        varchar(64) not null,
  received_at datetime(6) not null
);
