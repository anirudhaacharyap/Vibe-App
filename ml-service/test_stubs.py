# ====================================================================
# Quick Smoke Test for Python gRPC Stubs
# ====================================================================
# Run this script to make sure the stubs imported correctly.
# If it runs without errors and prints the protobuf message, you're good!

import sys
import os

# Ensure Python looks in the 'generated' folder for imports
# (This is needed because grpcio-tools generates files expecting them to be in the Python path)
sys.path.append(os.path.join(os.path.dirname(__file__), 'generated'))

try:
    # We import the message classes (pb2) and the service classes (pb2_grpc)
    import vibe_services_pb2 as pb2
    import vibe_services_pb2_grpc as pb2_grpc
except ImportError as e:
    print(f"Failed to import gRPC stubs: {e}")
    print("Did you run the protoc generation command?")
    sys.exit(1)

# Instantiate a message class using some dummy data
request = pb2.VectorizeRequest(
    artist_names=["Daft Punk", "The Weeknd"],
    play_weights=[0.8, 0.4]
)

# Print the serialized Protobuf message!
print("="*40)
print("SUCCESS! Stubs imported correctly.")
print("="*40)
print("Here is a serialized message:\n")
print(request)
