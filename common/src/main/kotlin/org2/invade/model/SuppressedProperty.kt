/*
 * SuppressedProperty.java
 *
 * Created on August 17, 2005, 3:02 PM
 *
 */
package org2.invade.model

import java.lang.annotation.Retention
import java.lang.annotation.RetentionPolicy

@Retention(RetentionPolicy.RUNTIME)
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.PROPERTY_GETTER, AnnotationTarget.PROPERTY_SETTER)
annotation class SuppressedProperty(val value: Boolean = true)