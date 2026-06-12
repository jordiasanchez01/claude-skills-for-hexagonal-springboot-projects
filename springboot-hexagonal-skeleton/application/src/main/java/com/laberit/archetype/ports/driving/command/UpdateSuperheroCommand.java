package com.laberit.archetype.ports.driving.command;

public record UpdateSuperheroCommand(Long id, String name, String company, Integer creationYear) {}
