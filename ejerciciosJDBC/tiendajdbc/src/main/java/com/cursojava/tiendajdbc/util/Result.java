package com.cursojava.tiendajdbc.util;

import java.util.NoSuchElementException;
import java.util.function.Consumer;
import java.util.function.Function;

// Resultado explícito de una operación que puede fallar: o un valor (Ok) o un
// error (Err). Alternativa a Optional<T> cuando se quiere explicar POR QUÉ
// falló, y a excepciones cuando el fallo es parte del flujo normal.
// Equivalente conceptual a Result<T,E> en Rust o Either<E,T> en Scala/Kotlin.
public sealed interface Result<T, E> {

    record Ok<T, E>(T value) implements Result<T, E> {}
    record Err<T, E>(E error) implements Result<T, E> {}

    static <T, E> Result<T, E> ok(T value) { return new Ok<>(value); }
    static <T, E> Result<T, E> err(E error) { return new Err<>(error); }

    default boolean isOk() { return this instanceof Ok<T, E>; }
    default boolean isErr() { return this instanceof Err<T, E>; }

    default T orElseThrow() {
        if (this instanceof Ok<T, E> ok) return ok.value();
        throw new NoSuchElementException("Result es Err: " + ((Err<T, E>) this).error());
    }

    default <U> Result<U, E> map(Function<T, U> fn) {
        return switch (this) {
            case Ok<T, E> ok -> Result.ok(fn.apply(ok.value()));
            case Err<T, E> err -> Result.err(err.error());
        };
    }

    default void ifOk(Consumer<T> fn) {
        if (this instanceof Ok<T, E> ok) fn.accept(ok.value());
    }

    default void ifErr(Consumer<E> fn) {
        if (this instanceof Err<T, E> err) fn.accept(err.error());
    }

    default void match(Consumer<T> onOk, Consumer<E> onErr) {
        switch (this) {
            case Ok<T, E> ok -> onOk.accept(ok.value());
            case Err<T, E> err -> onErr.accept(err.error());
        }
    }
}
