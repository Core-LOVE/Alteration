package io.github.katebulka.alteration.compat.yacl;

@FunctionalInterface
public interface IconInterfaceProvider<E extends Enum<E>> {
	IconInterface getIcon(E value);

	final class None implements IconInterfaceProvider<None.DummyEnum> {
		public enum DummyEnum {}

		@Override
		public IconInterface getIcon(DummyEnum value) {
			return null;
		}
	}
}
