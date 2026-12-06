package io.github.katebulka.alteration.utils;

import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public enum ModTriState {
	FALSE,
	DEFAULT,
	TRUE;

	public static ModTriState of(boolean bool) {
		return bool ? TRUE : FALSE;
	}

	public static ModTriState of(@Nullable Boolean bool) {
		return bool == null ? DEFAULT : of(bool.booleanValue());
	}

	public boolean get() {
		return this == TRUE;
	}

	@Nullable
	public Boolean getBoxed() {
		return this == DEFAULT ? null : this.get();
	}

	public boolean orElse(boolean value) {
		return this == DEFAULT ? value : this.get();
	}

	public boolean orElseGet(BooleanSupplier supplier) {
		return this == DEFAULT ? supplier.getAsBoolean() : this.get();
	}

	public <X extends Throwable> boolean orElseThrow(Supplier<X> exceptionSupplier) throws X {
		if (this != DEFAULT) {
			return this.get();
		}

		throw exceptionSupplier.get();
	}
}
