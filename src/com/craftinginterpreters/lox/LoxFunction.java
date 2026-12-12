package com.craftinginterpreters.lox;

import java.util.List;

class LoxFunction implements LoxCallable {
    private final Stmt.Function declaration;

    private final List<Token> params;
    private final List<Stmt> body;
    private final Environment closure;

    private final boolean isInitializer;

    LoxFunction(Stmt.Function declaration, Environment closure, boolean isInitializer) {
        this.isInitializer = isInitializer;
        this.declaration = declaration;
        this.params = declaration.params;
        this.body = declaration.body;
        this.closure = closure;
    }

    LoxFunction(Expr.Lambda declaration, Environment closure) {
        this.isInitializer = false;
        this.declaration = null;
        this.params = declaration.params;
        this.body = declaration.body;
        this.closure = closure;
    }

    LoxFunction bind(LoxInstance instance) {
        Environment environment = new Environment(closure);
        environment.define("this", instance);
        assert declaration != null;
        return new LoxFunction(declaration, environment, isInitializer);
    }

    @Override
    public Object call(Interpreter interpreter, List<Object> arguments) {
        // Create a new environment for each call and pass the global environment
        Environment environment = new Environment(closure);
        // For each parameter in the function add the argument to the identifier
        for (int i = 0; i < params.size(); i++) {
            environment.define(params.get(i).lexeme(),
                    arguments.get(i));
        }

        // Execute the block of code and use the Return exception to unwind back to here
        // if the interpreter hits a return
        try {
            interpreter.executeBlock(body, environment);
        } catch (Return returnValue) {
            if (isInitializer) return closure.getAt(0, "this");

            return returnValue.value;
        }

        if (isInitializer) return closure.getAt(0, "this");
        return null;
    }

    @Override
    public int arity() {
        return params.size();
    }

    @Override
    public String toString() {
        if (declaration != null) {
            return "<fn " + declaration.name.lexeme() + ">";
        }
        return "<lambda>";
    }
}