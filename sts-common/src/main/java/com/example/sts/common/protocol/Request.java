package com.example.sts.common.protocol;

import java.util.UUID;

/**
 * A client message that expects exactly one {@code Response} carrying the same id.
 */
public interface Request {

    UUID requestId();
}
