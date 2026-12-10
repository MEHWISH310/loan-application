package com.loanapp.loanapplication;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class ModuleBoundaryTest {

    private static JavaClasses appClasses;

    @BeforeAll
    static void importClasses() {
        appClasses = new ClassFileImporter()
                .withImportOption(new ImportOption.DoNotIncludeTests())
                .importPackages("com.loanapp.loanapplication");
    }

    @Test
    void loanUsesUserOnlyThroughItsPublicApi() {
        noClasses().that().resideInAPackage("..loan..")
                .should().dependOnClassesThat().resideInAnyPackage("..user.client..")
                .check(appClasses);
    }

    @Test
    void userApiDoesNotKnowItsAdapterOrLoan() {
        noClasses().that().resideInAPackage("..user.api..")
                .should().dependOnClassesThat().resideInAnyPackage("..user.client..", "..loan..")
                .check(appClasses);
    }

    @Test
    void userDoesNotKnowAboutLoan() {
        noClasses().that().resideInAPackage("..user..")
                .should().dependOnClassesThat().resideInAPackage("..loan..")
                .check(appClasses);
    }

    @Test
    void sharedDoesNotDependOnFeatureModules() {
        noClasses().that().resideInAPackage("..shared..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "..user..", "..loan..", "..score..", "..eligibility..")
                .check(appClasses);
    }

    @Test
    void scoreAndEligibilityStayIndependentOfUserAndLoan() {
        noClasses().that().resideInAnyPackage("..score..", "..eligibility..")
                .should().dependOnClassesThat().resideInAnyPackage("..user..", "..loan..")
                .check(appClasses);
    }
}