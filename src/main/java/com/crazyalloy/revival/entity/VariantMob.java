package com.crazyalloy.revival.entity;

/** A creature that picks one of several textures (index into the renderer's texture list). */
public interface VariantMob {
    int textureVariant();
}
