package it.unisa.diem.se.universityclassroomreservationapp.controller;

import it.unisa.diem.se.universityclassroomreservationapp.AppBootstrap;

/** Contratto per i controller che ricevono i servizi condivisi dell'applicazione. */
public interface ControllerAware {
    /** Imposta i servizi utilizzati dalla schermata. */
    void setBootstrap(AppBootstrap bootstrap);
}
