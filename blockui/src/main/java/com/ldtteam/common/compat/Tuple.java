package com.ldtteam.common.compat;

/**
 * Mutable pair, stands in for the tuple class which vanilla no longer ships.
 */
public class Tuple<A, B>
{
    private A first;
    private B second;

    public Tuple(final A first, final B second)
    {
        this.first = first;
        this.second = second;
    }

    public A getA()
    {
        return first;
    }

    public void setA(final A value)
    {
        first = value;
    }

    public B getB()
    {
        return second;
    }

    public void setB(final B value)
    {
        second = value;
    }

    @Override
    public String toString()
    {
        return "(" + first + ", " + second + ")";
    }
}
