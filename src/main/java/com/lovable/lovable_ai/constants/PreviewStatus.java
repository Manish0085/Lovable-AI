package com.lovable.lovable_ai.constants;

/**
 * Represents the lifecycle status of a project preview environment.
 */
public enum PreviewStatus {

    /**
     * Preview environment is being provisioned.
     */
    CREATING,

    /**
     * Preview environment is running and accessible.
     */
    RUNNING,

    /**
     * Preview environment failed to start or encountered an error.
     */
    FAILED,

    /**
     * Preview environment has been stopped or terminated.
     */
    TERMINATED
}