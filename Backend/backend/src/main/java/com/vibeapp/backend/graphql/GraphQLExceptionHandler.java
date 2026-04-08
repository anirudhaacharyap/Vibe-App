package com.vibeapp.backend.graphql;

import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.ControllerAdvice;

/**
 * GraphQLExceptionHandler — Customizes GraphQL Error Arrays.
 * 
 * Unlike REST (where we change HTTP 500 to HTTP 400 or 403),
 * GraphQL ALWAYS returns HTTP 200. If something breaks inside a resolver,
 * we map the Exception message safely into the "errors": [] sub-block 
 * of the JSON payload.
 */
@ControllerAdvice
@Component
public class GraphQLExceptionHandler extends DataFetcherExceptionResolverAdapter {

    @Override
    protected GraphQLError resolveToSingleError(Throwable ex, DataFetchingEnvironment env) {
        
        if (ex instanceof AccessDeniedException) {
            return GraphqlErrorBuilder.newError()
                    .message("Not authorized")
                    .errorType(ErrorType.FORBIDDEN)
                    .path(env.getExecutionStepInfo().getPath())
                    .location(env.getField().getSourceLocation())
                    .build();
        } 
        else if (ex instanceof RuntimeException) {
            return GraphqlErrorBuilder.newError()
                    .message(ex.getMessage())
                    .errorType(ErrorType.BAD_REQUEST)
                    .path(env.getExecutionStepInfo().getPath())
                    .location(env.getField().getSourceLocation())
                    .build();
        }

        return super.resolveToSingleError(ex, env);
    }
}
