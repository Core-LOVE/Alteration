package io.github.katebulka.alteration.other;

import io.github.katebulka.alteration.compat.yacl.IconInterfaceProvider;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface ConfigOption {
	String key();
	String category() default "general";
	float min() default 0f;
	float max() default 1f;
	float interval() default 1f;
	String type() default "default";
	Class<? extends IconInterfaceProvider<?>> icon() default IconInterfaceProvider.None.class;
	String block() default "";
	String item() default "";
	boolean allow_alpha() default true;
	String group() default "";
}
