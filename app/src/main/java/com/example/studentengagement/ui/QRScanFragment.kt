package com.example.studentengagement.ui

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.util.Log
import android.util.Size
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.addCallback
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.LifecycleOwner
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.fragment.findNavController
import com.example.studentengagement.MainActivity
import com.example.studentengagement.MainActivityViewModel
import com.example.studentengagement.R
import com.example.studentengagement.databinding.FragmentQRScanBinding
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.gms.tasks.Task
import com.google.common.util.concurrent.ListenableFuture
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.ZoomSuggestionOptions
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors


class QRScanFragment() : Fragment(), LifecycleOwner {

    private lateinit var binding: FragmentQRScanBinding
    private lateinit var cameraProviderFuture : ListenableFuture<ProcessCameraProvider>
    private lateinit var camera: Camera
    private lateinit var imageAnalysis: ImageAnalysis
    private lateinit var cameraProvider: ProcessCameraProvider

    var isQRCaptured = false

    private val mContext: Context by lazy {
        requireContext()
    }

    private val mainActivityViewModel: MainActivityViewModel by activityViewModels<MainActivityViewModel>()


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentQRScanBinding.inflate(layoutInflater, container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        startCamera()
    }

    private fun startCamera() {
        cameraProviderFuture = ProcessCameraProvider.getInstance(mContext)
        cameraProviderFuture.addListener({
            cameraProvider = cameraProviderFuture.get()
            bindPreviewAndAnalyzer(cameraProvider, getCameraFeedAnalyzer())
        }, ContextCompat.getMainExecutor(mContext))
    }

    private fun bindPreviewAndAnalyzer(cameraProvider: ProcessCameraProvider, cameraAnalysis: ImageAnalysis) {
        val preview: Preview = Preview.Builder().build()
        preview.setSurfaceProvider(binding.cameraPreview.surfaceProvider)

        val cameraSelector : CameraSelector = CameraSelector.Builder()
            .requireLensFacing(CameraSelector.LENS_FACING_BACK)
            .build()

        cameraProvider.unbindAll()
        isQRCaptured = false
        camera = cameraProvider
            .bindToLifecycle(this as LifecycleOwner, cameraSelector, cameraAnalysis, preview)
    }



    private fun getCameraFeedAnalyzer(): ImageAnalysis {
        imageAnalysis = ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()

        imageAnalysis.setAnalyzer(Executors.newSingleThreadExecutor(),this::analyzeImageProxy)

        return imageAnalysis
    }


    private fun analyzeImageProxy(imageProxy: ImageProxy) {
        @SuppressLint("UnsafeOptInUsageError")

        val mediaImage = imageProxy.image ?: return
        val option = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE, Barcode.FORMAT_AZTEC)
            .setZoomSuggestionOptions(
                ZoomSuggestionOptions.Builder { setZoom(it) }
                    .setMaxSupportedZoomRatio(camera.cameraInfo.zoomState.value!!.maxZoomRatio)
                    .build()
            )
            .build()
        val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

        val scanner = BarcodeScanning.getClient(option)

        scanner.process(image)
            .addOnSuccessListener(this::onImageScanSuccessListener)
            .addOnCompleteListener {
                imageProxy.close() // Close the imageProxy when done
            }


    }

    private fun onImageScanSuccessListener(barcodes: MutableList<Barcode>) {
        if (barcodes.isNotEmpty() && !isQRCaptured) {
            with(barcodes.first()) {
                if (valueType == Barcode.FORMAT_QR_CODE) return
                isQRCaptured = true

                Log.d("QR Code", "Scanned QR code: $rawValue")
                cameraProvider.unbindAll()
                mainActivityViewModel.setTag("$rawValue")
                cameraProviderFuture.cancel(true)

                if (rawValue == null) {
                    Toast.makeText(
                        mContext,
                        "Qr Code is Null",
                        Toast.LENGTH_SHORT
                    ).show()
                    return
                }

                val qrString = rawValue!!.split("_")
                if (qrString.size == 3 && qrString[2] == "StudentEngagement") {
                    val action = com.example.studentengagement.ui.QRScanFragmentDirections
                        .actionQrScanFragmentToSessionFragment(rawValue!!)
                    findNavController().navigate(action)
                }

            }
        }
    }

    private fun setZoom(zoomRatio: Float): Boolean {
        camera.cameraControl.setZoomRatio(zoomRatio)
        return true
    }

    companion object {
        val TAG: String = Companion::class.java.simpleName
    }
}