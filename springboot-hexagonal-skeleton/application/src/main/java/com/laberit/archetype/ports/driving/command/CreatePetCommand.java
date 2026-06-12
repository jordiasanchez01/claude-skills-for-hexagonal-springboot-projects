package com.laberit.archetype.ports.driving.command;

public record CreatePetCommand(String name, String species, int birthYear, String owner) {}
