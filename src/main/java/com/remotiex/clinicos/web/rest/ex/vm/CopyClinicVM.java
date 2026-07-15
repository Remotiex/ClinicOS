package com.remotiex.clinicos.web.rest.ex.vm;

import java.util.Set;

/** Which sections to copy from the source clinic into the target. Null/empty {@code sections} = all. */
public class CopyClinicVM {

    public enum Section {
        DETAILS,
        POLICY,
        STAFF,
        SERVICES,
        SHIFTS,
        COMPENSATION,
    }

    private Set<Section> sections;

    public Set<Section> getSections() {
        return sections;
    }

    public void setSections(Set<Section> sections) {
        this.sections = sections;
    }
}
