package com.alessiodp.libby.maven.resolver;

import org.eclipse.aether.RepositoryException;
import org.eclipse.aether.collection.DependencyCollectionContext;
import org.eclipse.aether.collection.VersionFilter;
import org.eclipse.aether.version.Version;

import java.util.Iterator;
import java.util.Locale;

/**
 * Collapses version ranges to the highest matching stable release version (or highest overall version
 * if only pre-releases match), preventing combinatorial POM resolution on wide Maven version ranges.
 */
final class HighestReleaseVersionFilter implements VersionFilter {

    @Override
    public void filterVersions(VersionFilterContext context) throws RepositoryException {
        if (context.getCount() <= 1) {
            return;
        }

        Version bestRelease = null;
        Version highestAny = null;
        for (Version version : context) {
            highestAny = version;
            if (!isPreRelease(version.toString())) {
                bestRelease = version;
            }
        }

        Version selected = bestRelease != null ? bestRelease : highestAny;
        if (selected == null) {
            return;
        }

        Iterator<Version> iterator = context.iterator();
        while (iterator.hasNext()) {
            if (!selected.equals(iterator.next())) {
                iterator.remove();
            }
        }
    }

    @Override
    public VersionFilter deriveChildFilter(DependencyCollectionContext context) {
        return this;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof HighestReleaseVersionFilter;
    }

    @Override
    public int hashCode() {
        return HighestReleaseVersionFilter.class.hashCode();
    }

    private static boolean isPreRelease(String version) {
        String lower = version.toLowerCase(Locale.ROOT);
        if (lower.contains("-alpha")
                || lower.contains(".alpha")
                || lower.contains("-beta")
                || lower.contains(".beta")
                || lower.contains("-rc")
                || lower.contains(".rc")
                || lower.contains("-cr")
                || lower.contains("-snapshot")) {
            return true;
        }

        int milestoneIndex = lower.indexOf("-m");
        return milestoneIndex >= 0
                && milestoneIndex + 2 < lower.length()
                && Character.isDigit(lower.charAt(milestoneIndex + 2));
    }

}
