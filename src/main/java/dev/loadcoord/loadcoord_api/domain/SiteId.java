package dev.loadcoord.loadcoord_api.domain;

import java.util.Objects;

public record SiteId(String value) implements Comparable<SiteId> {

    public SiteId {
        Objects.requireNonNull(value, "Site identification is required");
        if (value.isBlank()){
            throw new IllegalArgumentException("site id connot be blank");
        }
    }

    public static SiteId of(String value){
        return new SiteId(value);
    }

    @Override
    public int compareTo(SiteId other){
        return value.compareTo(other.value);
    }

    @Override
    public String toString(){
        return value;
    }
}
