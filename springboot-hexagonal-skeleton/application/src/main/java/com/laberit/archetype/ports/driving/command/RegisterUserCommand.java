package com.laberit.archetype.ports.driving.command;

public record RegisterUserCommand(String username, String email, String password) {}
