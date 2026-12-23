package dev.ryanhcode.sable.mixinterface.entity;

/**
 * Remembers that a player was placed at a login point while being loaded
 */
public interface LoginPointExtension {

    /**
     * @return if a login point was used, once
     */
    boolean sable$takeUsedLoginPoint();
}
