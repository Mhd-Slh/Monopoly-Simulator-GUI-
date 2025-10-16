package com;

import java.io.Serializable;

public class Card implements Serializable
{
    private final String description;
    private final int value;

    public Card(String description, int value)
    {
        this.description = description;
        this.value = value;
    }

    public String getDescription() {return description;}
    public int getValue() {return value;}

}
