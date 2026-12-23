import json
import numpy as np
import onnxruntime as ort
from PIL import Image

R = "api/src/test/resources/parity/"

sess = ort.InferenceSession(
    "api/src/main/resources/model/cnn.onnx"
)

name = sess.get_inputs()[0].name

worst = 0

with open(R + "parity.json", encoding="utf-8") as f:
    parity_data = json.load(f)

for it in parity_data:

    x = np.asarray(
        Image.open(R + it["file"])
        .convert("RGB")
        .resize((128, 128), Image.Resampling.NEAREST),
        dtype=np.float32
    )[None] / 255.0

    p = float(sess.run(None, {name: x})[0][0][0])

    worst = max(worst, abs(p - it["p_dog"]))

    print(
        it["file"],
        it["label"],
        round(p, 3),
        it["p_dog"]
    )

print("max difference:", worst)

assert worst < 1e-3, "ONNX does not match Keras"

print("ONNX verification successful!")