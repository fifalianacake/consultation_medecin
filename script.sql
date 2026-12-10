insert into patients (nom, prenom, date_naissance, sexe,telephone,adresse) values ('Rktm', 'Tojo', '2008-06-06', 'M', '1234567890', '123 Main St');

-- paramaetre:temp,tension arterielle,poids,pulse; ordonance:posology,medicament,duree
-- table association : consultation,patient,medecin,etablissement mediacle 
-- qrcode in virtual host in java project .qr cde points to php 
create table if not exists etablissements (
    id        serial primary key,
    nom       text not null,
    adresse   text,
    telephone text
);

create table if not exists medecins (
    id         serial primary key,
    nom        text not null,
    prenom     text,
    specialite text,
    telephone  text
);
create table consultations (
    id                serial primary key,
    patient_id        int not null references patients(id),
    medecin_id        int not null references medecins(id),
    etablissement_id  int not null references etablissements(id),
    date_consultation timestamptz not null default current_timestamp,
    motif             text,
    diagnostic        text,
    observations      text
);

create table ordonnances (
    id               serial primary key,
    consultation_id  int not null unique references consultations(id) on delete cascade,
    date_emission    timestamptz not null default current_timestamp
);

create table medicaments (
    id     serial primary key,
    nom    text not null,
    forme  text,
    dosage text
);

create table ordonnance_details (
    id             serial primary key,
    ordonnance_id  int not null references ordonnances(id) on delete cascade,
    medicament_id  int not null references medicaments(id),
    posologie      text not null,
    duree_jours    int check (duree_jours > 0),
    quantite       int check (quantite > 0)
);

create table parametres (
    id                   serial primary key,
    consultation_id      int not null unique references consultations(id) on delete cascade,
    temperature          numeric(4,1) check (temperature between 30 and 45),
    tension_systolique   int,
    tension_diastolique  int,
    poids                numeric(5,2) check (poids > 0),
    pouls                int check (pouls > 0)
);

create index on consultations (patient_id);
create index on consultations (medecin_id);
create index on consultations (etablissement_id);
create index on ordonnance_details (ordonnance_id);