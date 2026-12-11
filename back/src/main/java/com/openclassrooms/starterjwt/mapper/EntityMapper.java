package com.openclassrooms.starterjwt.mapper;

import java.util.List;

/**
 * Définit les conversions entre une entité et son objet de transfert.
 *
 * @param <D> type de l’objet de transfert
 * @param <E> type de l’entité
 */
public interface EntityMapper<D, E> {

    /**
     * Convertit un objet de transfert en entité.
     *
     * @param dto objet à convertir
     * @return entité issue de la conversion
     */
    E toEntity(D dto);

    /**
     * Convertit une entité en objet de transfert.
     *
     * @param entity entité à convertir
     * @return objet de transfert issu de la conversion
     */
    D toDto(E entity);

    /**
     * Convertit une liste d’objets de transfert en entités.
     *
     * @param dtoList objets à convertir
     * @return liste des entités issues de la conversion
     */
    List<E> toEntity(List<D> dtoList);

    /**
     * Convertit une liste d’entités en objets de transfert.
     *
     * @param entityList entités à convertir
     * @return liste des objets de transfert issus de la conversion
     */
    List<D> toDto(List<E> entityList);
}
