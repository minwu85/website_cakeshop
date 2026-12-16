package com.cakeshop.controller;

/** Test helper in the same package: gives the tests access to the package-private safeBack(). */
public final class AdminCakeControllerAccess {
    private AdminCakeControllerAccess() { }

    public static String safeBack(String back) {
        return AdminCakeController.safeBack(back);
    }
}
