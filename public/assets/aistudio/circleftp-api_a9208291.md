# CircleFTP API (from a browser capture)

Base URL: http://new.circleftp.net:5000/api
No cookies or auth headers appeared in the capture. All requests are GET.

## Endpoints
| Purpose | Path |
|---|---|
| Home | /home-page/getHomePagePosts |
| Categories | /categories |
| Category list | /posts?categoryExact={id}&page=1&order=desc&limit=50 |
| Subcategory list | /posts?categoryExact={parentId},{subId}&page=1&order=desc&limit=50 |
| Search | /posts?searchTerm={urlEncodedText}&order=desc |
| Details | /posts/{id} |

Poster URL: http://new.circleftp.net:5000/uploads/{image or imageSm}

## Responses

Home:
{"latestPost":[Post], "categoryPosts":[{"id":6,"name":"English Movies","posts":[Post]}], "mostVisitedPosts":[Post]}

Post (fields vary by endpoint, so make everything except id and type optional):
{"id":106676,"title":"...","name":"The Cat in the Hat","type":"singleVideo","image":"uuid.jpeg","imageSm":"uuid.jpeg","quality":"1080p WEB-DL","watchTime":"1h 53m","year":"2026","metaData":"plot text"}

Categories:
[{"id":20,"name":"Animation Dubbed Movies","type":"main","parentId":null,"subCategory":[{"id":153,"name":"Animation Dubbed 2000 & Before","type":"sub","parentId":20}]}]

Category list:
{"posts":[Post],"pagination":{"total":717,"active":1,"limit":50,"pages":15}}

Search:
{"posts":[Post]}

## Details: "content" depends on "type"
- series (seen in a response):
  "content":[{"seasonName":"Season 1","episodes":[{"title":"Harry Potter S1E1","link":"http://ftp16.circleftp.net/FILE/.../file.mkv"}]}]
- singleVideo (from the site's code): "content" is one video URL string
- singleFile (from the site's code): "content" is one download URL string
- multiVideo, multiFile (from the site's code): "content" is a list of {"title","link"}

## Playback
- Use the link exactly as returned. It is already URL-encoded.
- Files can be MKV and on other hosts (ftp5, ftp16, ...). The server accepted Range requests.
- The browser sent Referer: http://new.circleftp.net/ with video requests. Send the same header.

## Network security
Allow cleartext HTTP for circleftp.net with includeSubdomains="true" only.
