package com.hitorro.build;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

/**
 * The CI build file must be hermetic: it may not touch $HOME (Jenkins shares one HOME
 * across repositories), and must pass the committed settings and a repo-local cache
 * explicitly to Maven.
 */
class CiBuildFileTest {

    private static final Path BUILD_FILE = Path.of("cloudstack.build.yaml");

    @Test
    void buildFileDoesNotReferenceHome() throws Exception {
        String content = Files.readString(BUILD_FILE);
        assertFalse(content.contains("HOME"), "cloudstack.build.yaml must not reference $HOME");
    }

    @Test
    void mavenIsGivenCommittedSettingsAndRepoLocalCache() throws Exception {
        String content = Files.readString(BUILD_FILE);
        assertTrue(Files.isRegularFile(Path.of(".mvn/ci-settings.xml")), ".mvn/ci-settings.xml must be committed");
        assertTrue(content.contains("-s .mvn/ci-settings.xml"), "mvn must be run with -s .mvn/ci-settings.xml");
        assertTrue(content.contains("-Dmaven.repo.local=\"$PWD/.mvn-repo\""),
                "mvn must use a repository-local cache");
    }
}
