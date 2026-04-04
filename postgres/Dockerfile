# =============================================================
# Vibe App — Custom PostgreSQL Dockerfile
# =============================================================
# Why do we need a Dockerfile instead of just an image?
# Because no official image has BOTH PostGIS (for geospatial) 
# AND pgvector (for AI). 
# We start with PostGIS, then manually install pgvector on top.
# =============================================================

# Start with the official PostGIS image (PostgreSQL 15 + PostGIS 3.3)
FROM postgis/postgis:15-3.3

# Switch to the root user so we have permission to install packages
USER root

# This RUN block executes normal Linux commands inside the container
# while it's being built.
# What this does:
# 1. Updates apt package lists
# 2. Installs tools needed to compile code (git, make, gcc, postgres-dev)
# 3. Downloads the pgvector source code from GitHub (version v0.5.1)
# 4. Compiles it and installs it into PostgreSQL
# 5. Cleans up to keep the final image file size small
RUN apt-get update && \
    apt-get install -y git build-essential postgresql-server-dev-15 clang llvm pkg-config && \
    git clone --branch v0.5.1 https://github.com/pgvector/pgvector.git /tmp/pgvector && \
    cd /tmp/pgvector && \
    make && make install && \
    cd / && \
    rm -rf /tmp/pgvector && \
    apt-get remove -y git build-essential postgresql-server-dev-15 clang llvm pkg-config && \
    apt-get autoremove -y && \
    rm -rf /var/lib/apt/lists/*
