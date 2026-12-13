# 04 - Kubernetes Fundamentals

## Overview
Kubernetes (K8s) orchestrates containers across a cluster: scheduling,
scaling, self-healing, service discovery, and rolling deployments. You declare
the **desired state** and controllers reconcile the **actual state**.

## Why it matters
- De-facto standard for running containers in production.
- Provides resilience and horizontal scaling automatically.
- Cloud-native platforms (EKS, GKE, AKS) are built on it.

## Diagram — Cluster architecture
```mermaid
flowchart TD
    subgraph ControlPlane["Control Plane"]
        API["API Server"]
        ETCD[(etcd)]
        Sched["Scheduler"]
        CM["Controller Manager"]
    end
    subgraph Node1["Worker Node"]
        K1[kubelet] --> P1[Pods]
        KP1[kube-proxy]
        CR1[container runtime]
    end
    subgraph Node2["Worker Node"]
        K2[kubelet] --> P2[Pods]
    end
    API --> ETCD
    Sched --> API
    CM --> API
    K1 --> API
    K2 --> API
```

## Core objects
| Object | Purpose |
|--------|---------|
| `Pod` | Smallest unit (one or more containers) |
| `ReplicaSet` | Maintains N pod replicas |
| `Deployment` | Manages ReplicaSets, rolling updates |
| `Service` | Stable network endpoint for pods |
| `Ingress` | HTTP(S) routing to services |
| `ConfigMap` | Non-secret config |
| `Secret` | Sensitive config |
| `Namespace` | Logical isolation |
| `StatefulSet` | Stateful apps with stable identity |
| `Job`/`CronJob` | Run-to-completion tasks |

## Declarative flow
```mermaid
flowchart LR
    YAML["kubectl apply -f"] --> API[API Server] --> ETCD[(desired state)]
    CM["Controller"] -->|reconcile| ETCD
    CM --> Pods
```

## Deployment example
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: shop
spec:
  replicas: 3
  selector:
    matchLabels: { app: shop }
  template:
    metadata:
      labels: { app: shop }
    spec:
      containers:
        - name: shop
          image: registry.example.com/shop:1.0.0
          ports: [{ containerPort: 8080 }]
          envFrom:
            - configMapRef: { name: shop-config }
            - secretRef: { name: shop-secrets }
          resources:
            requests: { cpu: "250m", memory: "256Mi" }
            limits:   { cpu: "500m", memory: "512Mi" }
          readinessProbe:
            httpGet: { path: /actuator/health/readiness, port: 8080 }
          livenessProbe:
            httpGet: { path: /actuator/health/liveness, port: 8080 }
```

## Service
```yaml
apiVersion: v1
kind: Service
metadata: { name: shop }
spec:
  selector: { app: shop }
  ports:
    - port: 80
      targetPort: 8080
  type: ClusterIP
```
Types: `ClusterIP` (internal), `NodePort`, `LoadBalancer`, `ExternalName`.

## Ingress
```yaml
apiVersion: networking.k8s.io/v1
kind: Ingress
metadata:
  name: shop
spec:
  ingressClassName: nginx
  rules:
    - host: shop.example.com
      http:
        paths:
          - path: /
            pathType: Prefix
            backend:
              service:
                name: shop
                port: { number: 80 }
```

## ConfigMaps & Secrets
```yaml
apiVersion: v1
kind: ConfigMap
metadata: { name: shop-config }
data:
  SPRING_PROFILES_ACTIVE: prod
---
apiVersion: v1
kind: Secret
metadata: { name: shop-secrets }
type: Opaque
stringData:
  DB_PASSWORD: "secret"
```
Secrets are base64-encoded, not encrypted by default — enable encryption at rest
and use external secret stores.

## Scaling & updates
```bash
kubectl scale deployment shop --replicas=5
kubectl set image deployment/shop shop=registry/shop:1.1.0
kubectl rollout status deployment/shop
kubectl rollout undo deployment/shop
```
Rolling update replaces pods gradually, respecting `maxSurge`/`maxUnavailable`.

## Essential kubectl commands
```bash
kubectl get pods
kubectl get deploy,svc,ingress
kubectl describe pod <name>
kubectl logs -f <pod>
kubectl exec -it <pod> -- sh
kubectl apply -f manifest.yaml
kubectl delete -f manifest.yaml
kubectl get events --sort-by=.lastTimestamp
kubectl port-forward svc/shop 8080:80
```

## Probes
| Probe | Question |
|-------|----------|
| Readiness | Can it receive traffic now? |
| Liveness | Is it still alive (restart if not)? |
| Startup | Has it finished starting? |

## HPA (autoscaling)
```yaml
apiVersion: autoscaling/v2
kind: HorizontalPodAutoscaler
metadata: { name: shop }
spec:
  scaleTargetRef: { apiVersion: apps/v1, kind: Deployment, name: shop }
  minReplicas: 2
  maxReplicas: 10
  metrics:
    - type: Resource
      resource: { name: cpu, target: { type: Utilization, averageUtilization: 70 } }
```

## Common Pitfalls
- No resource requests/limits → noisy neighbors / eviction.
- `latest` image tags → unpredictable rollouts.
- No readiness probe → traffic to unready pods.
- Storing state in pods (use StatefulSets/volumes).
- Secrets as plain strings in manifests.
- Missing `namespace` isolation.

## Revision Points
1. Kubernetes reconciles desired vs actual state.
2. Pods → ReplicaSets → Deployments.
3. Services give stable networking; Ingress routes HTTP.
4. Probes + resources are essential for reliability.
5. Rolling updates and HPA enable zero-downtime scaling.

## Practice Exercises

1. **Basic — Deploy and inspect a pod.** Apply a minimal deployment and check it:
   ```bash
   kubectl create deployment web --image=nginx:1.27 --replicas=2
   kubectl get pods -l app=web
   kubectl describe deployment web
   ```
   Expected output: 2 pods in `Running` state and a deployment showing `2/2` ready replicas.

2. **Intermediate — Expose and roll out an update.** 
   ```bash
   kubectl expose deployment web --port=80 --type=ClusterIP
   kubectl set image deployment/web nginx=nginx:1.27.1
   kubectl rollout status deployment/web
   kubectl rollout history deployment/web
   ```
   Expected: rollout completes successfully, service has a stable ClusterIP, and history shows a new revision.

3. **Challenge — Add health checks and resources.** Patch/apply a manifest with probes and limits:
   ```yaml
   resources:
     requests: { cpu: "100m", memory: "128Mi" }
     limits: { cpu: "250m", memory: "256Mi" }
   readinessProbe:
     httpGet: { path: /, port: 80 }
     initialDelaySeconds: 5
   ```
   Expected: `kubectl describe pod <name>` shows readiness probe configured; pods become `Ready` only after the probe passes and are restarted if liveness fails.
