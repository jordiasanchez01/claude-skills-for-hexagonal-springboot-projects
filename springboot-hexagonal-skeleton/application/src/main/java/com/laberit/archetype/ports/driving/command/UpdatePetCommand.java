package com.laberit.archetype.ports.driving.command;

public record UpdatePetCommand(Long id, String name, String species, Integer birthYear, String owner) {}
