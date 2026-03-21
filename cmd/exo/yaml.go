package main

import (
	"fmt"
	"os"

	"gopkg.in/yaml.v3"

	pb "git.wntrmute.dev/kyle/exo/proto/exo/v1"
)

// yamlArtifact mirrors the YAML format from ark/go-v2 for import compatibility.
type yamlArtifact struct {
	ID         string         `yaml:"id"`
	Type       string         `yaml:"type"`
	Citation   *yamlCitation  `yaml:"citation"`
	Latest     string         `yaml:"latest"`
	Tags       []string       `yaml:"tags"`
	Categories []string       `yaml:"categories"`
	Snapshots  []yamlSnapshot `yaml:"snapshots"`
	Metadata   []yamlMetadata `yaml:"metadata"`
}

type yamlCitation struct {
	ID        string         `yaml:"id"`
	DOI       string         `yaml:"doi"`
	Title     string         `yaml:"title"`
	Year      int            `yaml:"year"`
	Published string         `yaml:"published"`
	Authors   []string       `yaml:"authors"`
	Publisher *yamlPublisher `yaml:"publisher"`
	Source    string         `yaml:"source"`
	Abstract  string         `yaml:"abstract"`
}

type yamlPublisher struct {
	Name    string `yaml:"name"`
	Address string `yaml:"address"`
}

type yamlSnapshot struct {
	ID       string        `yaml:"id"`
	Stored   int64         `yaml:"stored"`
	Datetime string        `yaml:"datetime"`
	Citation *yamlCitation `yaml:"citation"`
	Source   string        `yaml:"source"`
	Blobs    []yamlBlobRef `yaml:"blobs"`
}

type yamlBlobRef struct {
	Format string `yaml:"format"`
	Path   string `yaml:"path"`
}

type yamlMetadata struct {
	Key      string `yaml:"key"`
	Contents string `yaml:"contents"`
	Type     string `yaml:"type"`
}

func loadYAMLArtifact(path string) (*pb.Artifact, error) {
	data, err := os.ReadFile(path) //nolint:gosec // user-provided import file
	if err != nil {
		return nil, fmt.Errorf("failed to read %s: %w", path, err)
	}

	var ya yamlArtifact
	if err := yaml.Unmarshal(data, &ya); err != nil {
		return nil, fmt.Errorf("failed to parse %s: %w", path, err)
	}

	art := &pb.Artifact{
		Id:         ya.ID,
		Type:       ya.Type,
		Latest:     ya.Latest,
		Tags:       ya.Tags,
		Categories: ya.Categories,
	}

	if ya.Citation != nil {
		art.Citation = yamlCitationToProto(ya.Citation)
	}

	for _, m := range ya.Metadata {
		art.Metadata = append(art.Metadata, &pb.MetadataEntry{
			Key:   m.Key,
			Value: &pb.Value{Contents: m.Contents, Type: m.Type},
		})
	}

	for _, s := range ya.Snapshots {
		snap := &pb.Snapshot{
			Id:       s.ID,
			StoredAt: s.Stored,
			Datetime: s.Datetime,
			Source:   s.Source,
		}
		if s.Citation != nil {
			snap.Citation = yamlCitationToProto(s.Citation)
		}
		// Note: blob file reading is handled by the server via the blob store.
		// For import, we could read and send blob data here, but that would
		// require streaming. For now, blob paths are noted but not sent.
		art.Snapshots = append(art.Snapshots, snap)
	}

	return art, nil
}

func yamlCitationToProto(yc *yamlCitation) *pb.Citation {
	c := &pb.Citation{
		Id:        yc.ID,
		Doi:       yc.DOI,
		Title:     yc.Title,
		Year:      int32(yc.Year), //nolint:gosec // year values are always small
		Published: yc.Published,
		Authors:   yc.Authors,
		Source:    yc.Source,
		Abstract:  yc.Abstract,
	}
	if yc.Publisher != nil {
		c.Publisher = &pb.Publisher{
			Name:    yc.Publisher.Name,
			Address: yc.Publisher.Address,
		}
	}
	return c
}
