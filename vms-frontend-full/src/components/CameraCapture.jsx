import React, { useRef, useState, useEffect } from "react";

export default function CameraCapture({ onCapture }) {
  const videoRef = useRef(null);
  const canvasRef = useRef(null);
  const [capturedImage, setCapturedImage] = useState(null);
  const [stream, setStream] = useState(null);

  useEffect(() => {
    // Start webcam
    navigator.mediaDevices
      .getUserMedia({ video: true })
      .then((mediaStream) => {
        setStream(mediaStream);
        if (videoRef.current) {
          videoRef.current.srcObject = mediaStream;
        }
      })
      .catch((err) => console.error("Camera error:", err));

    return () => {
      // Stop webcam when component unmounts
      if (stream) {
        stream.getTracks().forEach((track) => track.stop());
      }
    };
  }, []);

  const capturePhoto = () => {
    const canvas = canvasRef.current;
    const video = videoRef.current;

    if (canvas && video) {
      const context = canvas.getContext("2d");
      canvas.width = video.videoWidth;
      canvas.height = video.videoHeight;
      context.drawImage(video, 0, 0, canvas.width, canvas.height);

      const dataUrl = canvas.toDataURL("image/jpeg");
      setCapturedImage(dataUrl);

      // Convert base64 → File object (so it works with FormData upload)
      const byteString = atob(dataUrl.split(",")[1]);
      const mimeString = dataUrl.split(",")[0].split(":")[1].split(";")[0];
      const ab = new ArrayBuffer(byteString.length);
      const ia = new Uint8Array(ab);
      for (let i = 0; i < byteString.length; i++) {
        ia[i] = byteString.charCodeAt(i);
      }
      const file = new File([ab], "capture.jpg", { type: mimeString });

      onCapture(file); // send to parent
    }
  };

  const retakePhoto = () => {
    setCapturedImage(null);
    if (videoRef.current && stream) {
      videoRef.current.srcObject = stream;
    }
  };

  return (
    <div>
      {!capturedImage ? (
        <>
          <video ref={videoRef} autoPlay width="300" height="200"></video>
          <br />
          <button type="button" onClick={capturePhoto}>
            Capture Photo
          </button>
        </>
      ) : (
        <>
          <img src={capturedImage} alt="Captured" width="300" />
          <br />
          <button type="button" onClick={retakePhoto}>
            Retake Photo
          </button>
        </>
      )}
      <canvas ref={canvasRef} style={{ display: "none" }}></canvas>
    </div>
  );
}
