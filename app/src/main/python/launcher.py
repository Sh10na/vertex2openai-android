"""Entry point called from Kotlin (ServerService).

Chaquopy runs this inside the APK. It wires the environment the upstream
project expects (STATE_DIR / API_KEY / PORT) and hands control to uvicorn.
"""
import os
import sys


def start_server(state_dir, api_key, port):
    os.environ["STATE_DIR"] = str(state_dir)
    os.environ["API_KEY"] = str(api_key)
    os.environ["PORT"] = str(port)

    here = os.path.dirname(os.path.abspath(__file__))
    if here not in sys.path:
        sys.path.insert(0, here)

    print("[launcher] python", sys.version)
    print("[launcher] state_dir =", state_dir)
    print("[launcher] cwd =", os.getcwd())

    import uvicorn
    from main import app

    uvicorn.run(
        app,
        host="127.0.0.1",
        port=int(port),
        log_level="info",
        access_log=True,
    )
