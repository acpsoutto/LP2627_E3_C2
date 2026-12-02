package com.upt.lp.objetosperdidos.entity;
/**
 * Tipos de conta de utilizador existentes no sistema.
 */
public enum TipoUtilizador {
    /** Utilizador comum, com acesso às funcionalidades normais da aplicação. */
    NORMAL,
    /** Utilizador com permissões de gestão. */
    GESTOR, 
    /** Utilizador banido, sem permissão para iniciar sessão. */
    BANIDO
}
