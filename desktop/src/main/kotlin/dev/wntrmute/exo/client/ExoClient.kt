package dev.wntrmute.exo.client

import io.grpc.ManagedChannel
import io.grpc.ManagedChannelBuilder
import exo.v1.ArtifactServiceGrpc
import exo.v1.Artifacts.CreateArtifactRequest
import exo.v1.Artifacts.GetArtifactRequest
import exo.v1.Artifacts.GetBlobRequest
import exo.v1.Artifacts.ListCategoriesRequest
import exo.v1.Artifacts.ListTagsRequest
import exo.v1.Artifacts.SearchByTagRequest
import exo.v1.Artifacts.StoreBlobRequest
import exo.v1.Artifacts.CreateTagRequest
import exo.v1.Artifacts.CreateCategoryRequest
import exo.v1.Kg.AddCellRequest
import exo.v1.Kg.AddEdgeRequest
import exo.v1.Kg.CreateNodeRequest
import exo.v1.Kg.GetEdgesRequest
import exo.v1.Kg.GetFactsRequest
import exo.v1.Kg.GetNodeRequest
import exo.v1.Kg.RecordFactRequest
import exo.v1.KnowledgeGraphServiceGrpc
import java.util.concurrent.TimeUnit

/**
 * gRPC client for the exod backend. All data access goes through this client.
 */
class ExoClient(private val host: String = "localhost", private val port: Int = 9090) {
    private val channel: ManagedChannel = ManagedChannelBuilder
        .forAddress(host, port)
        .usePlaintext()
        .build()

    private val artifactStub = ArtifactServiceGrpc.newBlockingStub(channel)
    private val kgStub = KnowledgeGraphServiceGrpc.newBlockingStub(channel)

    // --- Artifact operations ---

    fun createArtifact(request: CreateArtifactRequest) =
        artifactStub.createArtifact(request)

    fun getArtifact(id: String) =
        artifactStub.getArtifact(GetArtifactRequest.newBuilder().setId(id).build())

    fun storeBlob(snapshotId: String, format: String, data: ByteArray) =
        artifactStub.storeBlob(
            StoreBlobRequest.newBuilder()
                .setSnapshotId(snapshotId)
                .setFormat(format)
                .setData(com.google.protobuf.ByteString.copyFrom(data))
                .build()
        )

    fun getBlob(id: String) =
        artifactStub.getBlob(GetBlobRequest.newBuilder().setId(id).build())

    fun listTags() = artifactStub.listTags(ListTagsRequest.getDefaultInstance()).tagsList

    fun createTag(tag: String) =
        artifactStub.createTag(CreateTagRequest.newBuilder().setTag(tag).build())

    fun listCategories() =
        artifactStub.listCategories(ListCategoriesRequest.getDefaultInstance()).categoriesList

    fun createCategory(category: String) =
        artifactStub.createCategory(CreateCategoryRequest.newBuilder().setCategory(category).build())

    fun searchByTag(tag: String) =
        artifactStub.searchByTag(SearchByTagRequest.newBuilder().setTag(tag).build()).artifactIdsList

    // --- Knowledge Graph operations ---

    fun createNode(name: String, type: String = "note", parentId: String = "") =
        kgStub.createNode(
            CreateNodeRequest.newBuilder()
                .setName(name)
                .setType(type)
                .setParentId(parentId)
                .build()
        )

    fun getNode(id: String) =
        kgStub.getNode(GetNodeRequest.newBuilder().setId(id).build())

    fun addCell(nodeId: String, type: String, contents: ByteArray, ordinal: Int = 0) =
        kgStub.addCell(
            AddCellRequest.newBuilder()
                .setNodeId(nodeId)
                .setType(type)
                .setContents(com.google.protobuf.ByteString.copyFrom(contents))
                .setOrdinal(ordinal)
                .build()
        )

    fun recordFact(request: RecordFactRequest) = kgStub.recordFact(request)

    fun getFacts(entityId: String, currentOnly: Boolean = true) =
        kgStub.getFacts(
            GetFactsRequest.newBuilder()
                .setEntityId(entityId)
                .setCurrentOnly(currentOnly)
                .build()
        ).factsList

    fun addEdge(sourceId: String, targetId: String, relation: String) =
        kgStub.addEdge(
            AddEdgeRequest.newBuilder()
                .setSourceId(sourceId)
                .setTargetId(targetId)
                .setRelation(relation)
                .build()
        )

    fun getEdges(nodeId: String, direction: String = "both") =
        kgStub.getEdges(
            GetEdgesRequest.newBuilder()
                .setNodeId(nodeId)
                .setDirection(direction)
                .build()
        ).edgesList

    fun shutdown() {
        channel.shutdown().awaitTermination(SHUTDOWN_TIMEOUT_SECONDS, TimeUnit.SECONDS)
    }

    companion object {
        private const val SHUTDOWN_TIMEOUT_SECONDS = 5L
    }
}
