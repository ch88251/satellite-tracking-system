package com.example.sts.common.protocol;

import java.util.UUID;

/**
 * A server message answering the {@code Request} with the same id.
 */
public interface Response {

    UUID requestId();
}
